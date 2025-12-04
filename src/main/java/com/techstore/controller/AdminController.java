package com.techstore.controller;

import com.techstore.model.Order;
import com.techstore.model.Product;
import com.techstore.model.User;
import com.techstore.service.OrderService;
import com.techstore.service.ProductService;
import com.techstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

 @Controller @RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserService userService;

    // VULNERABILITY: No authentication check for admin panel
    @GetMapping
    public String adminDashboard(Model model) {
        // Should check if user is admin, but doesn't
        List<Product> products = productService.getAllProducts();
        List<Order> orders = orderService.getAllOrders();
        
        model.addAttribute("productCount", products.size());
        model.addAttribute("orderCount", orders.size());
        model.addAttribute("products", products);
        model.addAttribute("orders", orders);
        
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String manageProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "admin/products";
    }

    @PostMapping("/products/add")
    public String addProduct( @ModelAttribute Product product) {
        productService.saveProduct(product);
        return "redirect:/admin/products";
    }

    // VULNERABILITY: IDOR - anyone can delete any product
    @PostMapping("/products/delete/{id}")
    public String deleteProduct( @PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String manageOrders(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    // VULNERABILITY: Command injection
    @GetMapping("/system/ping")
    @ResponseBody
    public String pingSystem( @RequestParam String host) {
        StringBuilder output = new StringBuilder();
        try {
            String command = "ping -c 4 " + host; // No input validation
            Process process = Runtime.getRuntime().exec(command);
            
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        } catch (Exception e) {
            output.append("Error: ").append(e.getMessage());
        }
        return output.toString();
    }

    // VULNERABILITY: Information disclosure
    @GetMapping("/system/info")
    @ResponseBody
    public String systemInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
        info.append("OS: ").append(System.getProperty("os.name")).append("\n");
        info.append("User: ").append(System.getProperty("user.name")).append("\n");
        info.append("Working Dir: ").append(System.getProperty("user.dir")).append("\n");
        
        // Exposing environment variables
        System.getenv().forEach((key, value) -> 
            info.append(key).append("=").append(value).append("\n")
        );
        
        return info.toString();
    }
}
