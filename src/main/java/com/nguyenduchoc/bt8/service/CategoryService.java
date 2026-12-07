package com.nguyenduchoc.bt8.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.nguyenduchoc.bt8.dto.CategoryDTO;
import com.nguyenduchoc.bt8.entity.Category;
import com.nguyenduchoc.bt8.repository.CategoryRepository;
import com.nguyenduchoc.bt8.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ImageStorageService imageStorage;

    @Transactional(readOnly = true)
    public List<CategoryDTO> findAll() {
        return categories.findAll(Sort.by("categoryName", "categoryId")).stream()
                .map(CategoryService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDTO findById(Long id) {
        return toDto(findCategory(id));
    }

    public CategoryDTO create(String name, MultipartFile icon) {
        String normalizedName = name.strip();
        if (categories.existsByCategoryNameIgnoreCase(normalizedName)) {
            throw duplicateName();
        }
        return save(new Category(), normalizedName, icon);
    }

    public CategoryDTO update(Long id, String name, MultipartFile icon) {
        Category category = findCategory(id);
        String normalizedName = name.strip();
        if (categories.existsByCategoryNameIgnoreCaseAndCategoryIdNot(normalizedName, id)) {
            throw duplicateName();
        }
        return save(category, normalizedName, icon);
    }

    public CategoryDTO delete(Long id) {
        Category category = findCategory(id);
        if (products.existsByCategoryCategoryId(id)) {
            throw categoryInUse();
        }
        try {
            categories.delete(category);
            categories.flush();
        } catch (DataIntegrityViolationException exception) {
            throw categoryInUse();
        }
        cleanUpAfterTransaction(category.getIcon(), null);
        return toDto(category);
    }

    Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục " + id));
    }

    private CategoryDTO save(Category category, String name, MultipartFile icon) {
        category.setCategoryName(name);
        String newIcon = imageStorage.save(icon);
        if (newIcon != null) {
            cleanUpAfterTransaction(category.getIcon(), newIcon);
            category.setIcon(newIcon);
        }
        try {
            return toDto(categories.saveAndFlush(category));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateName();
        }
    }

    private void cleanUpAfterTransaction(String previousIcon, String newIcon) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                String unusedIcon = status == STATUS_COMMITTED ? previousIcon : newIcon;
                try {
                    imageStorage.delete(unusedIcon);
                } catch (java.io.UncheckedIOException exception) {
                    log.warn("Không thể dọn ảnh danh mục {}", unusedIcon, exception);
                }
            }
        });
    }

    private static CategoryDTO toDto(Category category) {
        return new CategoryDTO(category.getCategoryId(), category.getCategoryName(), category.getIcon());
    }

    private static ResponseStatusException duplicateName() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Tên danh mục đã tồn tại");
    }

    private static ResponseStatusException categoryInUse() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Danh mục đang có sản phẩm");
    }
}
