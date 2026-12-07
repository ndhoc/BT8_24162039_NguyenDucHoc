package com.nguyenduchoc.bt8.controller;

import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.dto.CategoryDTO;
import com.nguyenduchoc.bt8.service.CategoryService;
import com.nguyenduchoc.bt8.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;
    private final CategoryService categories;

    @ModelAttribute("categories")
    List<CategoryDTO> categories() {
        return categories.findAll();
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       Model model) {
        Page<ProductDTO> products = service.findAll(keyword, page, size);
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", products.getSize());
        return "products/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("product", new ProductDTO());
        model.addAttribute("formTitle", "Thêm sản phẩm");
        return "products/form";
    }

    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public String create(@Valid @ModelAttribute("product") ProductDTO dto, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Thêm sản phẩm");
            return "products/form";
        }
        try {
            service.create(dto);
        } catch (IllegalArgumentException | UncheckedIOException | ResponseStatusException e) {
            result.reject("product", e instanceof ResponseStatusException status ? status.getReason() : e.getMessage());
            model.addAttribute("formTitle", "Thêm sản phẩm");
            return "products/form";
        }
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", service.findById(id));
        model.addAttribute("formTitle", "Cập nhật sản phẩm");
        return "products/form";
    }

    @PostMapping(value = "/edit/{id}", consumes = "multipart/form-data")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("product") ProductDTO dto,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            dto.setImages(service.findById(id).getImages());
            model.addAttribute("formTitle", "Cập nhật sản phẩm");
            return "products/form";
        }
        try {
            service.update(id, dto);
        } catch (IllegalArgumentException | UncheckedIOException | ResponseStatusException e) {
            result.reject("product", e instanceof ResponseStatusException status ? status.getReason() : e.getMessage());
            dto.setImages(service.findById(id).getImages());
            model.addAttribute("formTitle", "Cập nhật sản phẩm");
            return "products/form";
        }
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/products";
    }

    @PostMapping("/image/delete/{imageId}")
    public String deleteImage(@PathVariable Long imageId, RedirectAttributes redirectAttributes) {
        Long productId = service.deleteImage(imageId);
        redirectAttributes.addFlashAttribute("success", "Xóa hình ảnh thành công");
        return "redirect:/products/edit/" + productId;
    }
}
