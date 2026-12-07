package com.nguyenduchoc.bt8.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.entity.Product;
import com.nguyenduchoc.bt8.entity.ProductImage;
import com.nguyenduchoc.bt8.mapper.ProductMapper;
import com.nguyenduchoc.bt8.repository.ProductImageRepository;
import com.nguyenduchoc.bt8.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {
    private final ProductRepository repository;
    private final ProductImageRepository imageRepository;
    private final ProductMapper mapper;
    private final ImageStorageService imageStorage;
    private final CategoryService categoryService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("id").descending());
        Page<Product> products = keyword == null || keyword.isBlank()
                ? repository.findAll(pageable)
                : repository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        return products.map(mapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> findByPriceAscending(Long categoryId) {
        List<Product> products = categoryId == null
                ? repository.findAllByOrderByPriceAscIdAsc()
                : repository.findByCategoryCategoryIdOrderByPriceAscIdAsc(categoryId);
        return products.stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        return mapper.toDTO(findProduct(id));
    }

    @Override
    public ProductDTO create(ProductDTO dto) {
        List<String> savedFiles = new ArrayList<>();
        try {
            Product product = mapper.toEntity(dto);
            assignCategory(product, dto.getCategoryId());
            repository.saveAndFlush(product);
            addImages(product, dto.getImageFiles(), savedFiles);
            return mapper.toDTO(product);
        } catch (RuntimeException e) {
            deleteFiles(savedFiles);
            throw e;
        }
    }

    @Override
    public ProductDTO update(Long id, ProductDTO dto) {
        Product product = findProduct(id);
        List<String> savedFiles = new ArrayList<>();
        try {
            mapper.updateEntity(dto, product);
            assignCategory(product, dto.getCategoryId());
            addImages(product, dto.getImageFiles(), savedFiles);
            repository.flush();
            return mapper.toDTO(product);
        } catch (RuntimeException e) {
            deleteFiles(savedFiles);
            throw e;
        }
    }

    @Override
    public void delete(Long id) {
        Product product = findProduct(id);
        List<String> files = product.getImages().stream().map(ProductImage::getImageUrl).toList();
        repository.delete(product);
        repository.flush();
        deleteFiles(files);
    }

    @Override
    public Long deleteImage(Long imageId) {
        ProductImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ImageNotFoundException(imageId));
        Product product = image.getProduct();
        Long productId = product.getId();
        String fileName = image.getImageUrl();
        boolean wasPrimary = Boolean.TRUE.equals(image.getPrimary());
        product.getImages().remove(image);
        imageRepository.delete(image);
        imageRepository.flush();

        if (wasPrimary && !product.getImages().isEmpty()) {
            ProductImage next = product.getImages().get(0);
            next.setPrimary(true);
            next.setDisplayOrder(0);
            imageRepository.saveAndFlush(next);
        }
        imageStorage.delete(fileName);
        return productId;
    }

    private void addImages(Product product, List<MultipartFile> files, List<String> savedFiles) {
        if (files == null) {
            return;
        }
        int order = product.getImages().stream().mapToInt(ProductImage::getDisplayOrder).max().orElse(-1) + 1;
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            String fileName = imageStorage.save(file);
            savedFiles.add(fileName);
            ProductImage image = new ProductImage();
            image.setImageUrl(fileName);
            image.setPrimary(product.getImages().isEmpty());
            image.setDisplayOrder(order++);
            product.addImage(image);
            imageRepository.saveAndFlush(image);
        }
    }

    private void deleteFiles(List<String> files) {
        for (String fileName : files) {
            imageStorage.delete(fileName);
        }
    }

    private Product findProduct(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void assignCategory(Product product, Long categoryId) {
        product.setCategory(categoryId == null ? null : categoryService.findCategory(categoryId));
    }
}
