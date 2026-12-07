package com.nguyenduchoc.bt8.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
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

    @GetMapping("/graphql/products")
    public String graphqlProducts(Model model) {
        model.addAttribute("graphqlMode", true);
        return ajaxProducts(model);
    }

    @GetMapping("/graphql/categories")
    public String graphqlCategories(Model model) {
        model.addAttribute("graphqlMode", true);
        return ajaxCategories(model);
    }
}
