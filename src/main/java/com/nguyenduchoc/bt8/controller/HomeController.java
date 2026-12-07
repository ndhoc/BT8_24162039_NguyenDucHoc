package com.nguyenduchoc.bt8.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.nguyenduchoc.bt8.service.ProductService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        var products = productService.findAll("", 0, 4);
        model.addAttribute("totalProducts", products.getTotalElements());
        model.addAttribute("latestProducts", products.getContent());
        return "home/index";
    }

    @GetMapping("/about")
    public String about() {
        return "home/about";
    }

    @GetMapping("/ajax/products")
    public String ajaxProducts(Model model) {
        model.addAttribute("productsMode", true);
        return "ajax/catalog";
    }

    @GetMapping("/ajax/categories")
    public String ajaxCategories(Model model) {
        model.addAttribute("productsMode", false);
        return "ajax/catalog";
    }
}
