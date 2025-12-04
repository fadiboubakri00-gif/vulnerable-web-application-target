package com.techstore.controller;

import com.techstore.model.Order;
import com.techstore.model.User;
import com.techstore.service.OrderService;
import com.techstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.util.List;
import java.util.Map;

 @Controller
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login( @RequestParam String email, 
                       @RequestParam String password, 
                       HttpSession session, 
                       Model model) {
        // VULNERABILITY: SQL Injection in authentication
        Map<String, Object> result = userService.authenticateUser(email, password);
        
        if ((Boolean) result.get("success")) {
            User user = (User) result.get("user");
            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userRole", user.getRole());
            return "redirect:/";
        } else {
            model.addAttribute("error", result.get("message"));
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register( @ModelAttribute User user, Model model) {
        // VULNERABILITY: No password strength validation
        // VULNERABILITY: No email validation
        // VULNERABILITY: Mass assignment - could set role to ADMIN
        
        if (userService.emailExists(user.getEmail())) {
            model.addAttribute("error", "Email already exists");
            return "register";
        }
        
        userService.registerUser(user);
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        // VULNERABILITY: IDOR - no verification that user can access this profile
        User user = userService.getUserById(userId);
        model.addAttribute("user", user);
        return "profile";
    }

    // VULNERABILITY: IDOR - anyone can view any user's profile
    @GetMapping("/profile/{id}")
    public String viewProfile( @PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile( @ModelAttribute User user, HttpSession session) {
        // VULNERABILITY: Mass assignment - could change role, email, etc.
        userService.updateUser(user);
        return "redirect:/profile";
    }


    // VULNERABILITY: IDOR - no authorization check
    @GetMapping("/order/{id}")
    public String viewOrder( @PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        return "order-detail";
    }

    // VULNERABILITY: Path traversal in document download
    @GetMapping("/documents/download")
    public String downloadDocument( @RequestParam String filename) {
        // No path validation
        File file = new File("documents/" + filename);
        // Would allow ../../../etc/passwd
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}