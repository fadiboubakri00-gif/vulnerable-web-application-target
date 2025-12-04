package com.techstore.controller;

import com.techstore.model.Product;
import com.techstore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

 @Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("categories", List.of("Smartphones", "Laptops", "Tablets", "Audio", "Wearables", "TVs"));
        return "index";
    }

    @GetMapping("/search")
    public String search( @RequestParam String q, Model model) {
        // VULNERABILITY: SQL Injection through search
        List<Product> products = productService.searchProducts(q);
        model.addAttribute("products", products);
        model.addAttribute("searchTerm", q);
        return "products";
    }
}