package com.techstore.controller;

import com.techstore.model.Product;
import com.techstore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

 @Controller @RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        // Cart is managed client-side with localStorage in this simple implementation
        return "cart";
    }

    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addToCart( @RequestParam Long productId, 
                                        @RequestParam(defaultValue = "1") Integer quantity,
                                        HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Product product = productService.getProductById(productId);
        if (product == null) {
            response.put("success", false);
            response.put("message", "Product not found");
            return response;
        }
        
        if (product.getStock() < quantity) {
            response.put("success", false);
            response.put("message", "Insufficient stock");
            return response;
        }
        
        // In a real app, cart would be stored in session or database
        response.put("success", true);
        response.put("message", "Product added to cart");
        response.put("productName", product.getName());
        
        return response;
    }

    @PostMapping("/update")
    @ResponseBody
    public Map<String, Object> updateCart( @RequestParam Long productId, 
                                         @RequestParam Integer quantity) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cart updated");
        return response;
    }

    @PostMapping("/remove")
    @ResponseBody
    public Map<String, Object> removeFromCart( @RequestParam Long productId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item removed from cart");
        return response;
    }
}