package com.techstore.controller;

import com.techstore.model.Product;
import com.techstore.model.Review;
import com.techstore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

 @Controller @RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public String listProducts( @RequestParam(required = false) String category, Model model) {
        List<Product> products;
        if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = productService.getAllProducts();
        }
        model.addAttribute("products", products);
        model.addAttribute("selectedCategory", category);
        return "products";
    }

    @GetMapping("/{id}")
    public String productDetail( @PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/";
        }
        model.addAttribute("product", product);
        return "product-detail";
    }

    // VULNERABILITY: Stored XSS through reviews
    @PostMapping("/{id}/review")
    public String addReview( @PathVariable Long id, 
                           @RequestParam Integer rating, 
                           @RequestParam String comment) {
        // No HTML sanitization - vulnerable to XSS
        // Review would be saved and displayed to other users
        return "redirect:/products/" + id;
    }

    // VULNERABILITY: Unrestricted file upload
    @PostMapping("/{id}/upload-image")
    public String uploadProductImage( @PathVariable Long id, 
                                    @RequestParam("file") MultipartFile file) {
        try {
            // No file type validation
            // No size limit check
            String filename = file.getOriginalFilename();
            String uploadDir = "uploads/products/";
            new File(uploadDir).mkdirs();
            
            file.transferTo(new File(uploadDir + filename));
            
            Product product = productService.getProductById(id);
            if (product != null) {
                product.setImageUrl("/uploads/products/" + filename);
                productService.saveProduct(product);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "redirect:/products/" + id;
    }
}