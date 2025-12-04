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
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

 @Controller @RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public String myOrders(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.getUserById(userId);
        List<Order> orders = orderService.getUserOrders(user);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/{id}")
    public String orderDetail( @PathVariable Long id, 
                             HttpSession session, 
                             Model model) {
        // VULNERABILITY: No authorization check - anyone can view any order
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        return "order-detail";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userService.getUserById(userId);
        model.addAttribute("user", user);
        return "checkout";
    }

    @PostMapping("/place")
    @ResponseBody
    public Map<String, Object> placeOrder( @RequestParam BigDecimal totalAmount,
                                         @RequestParam String shippingAddress,
                                         @RequestParam String paymentMethod,
                                         HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return response;
        }
        
        User user = userService.getUserById(userId);
        
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("PENDING");
        
        order = orderService.createOrder(order);
        
        response.put("success", true);
        response.put("message", "Order placed successfully");
        response.put("orderNumber", order.getOrderNumber());
        response.put("orderId", order.getId());
        
        return response;
    }

    @PostMapping("/{id}/cancel")
    @ResponseBody
    public Map<String, Object> cancelOrder( @PathVariable Long id) {
        // VULNERABILITY: No authorization check - anyone can cancel any order
        Map<String, Object> response = new HashMap<>();
        
        Order order = orderService.getOrderById(id);
        if (order == null) {
            response.put("success", false);
            response.put("message", "Order not found");
            return response;
        }
        
        order.setStatus("CANCELLED");
        orderService.updateOrder(order);
        
        response.put("success", true);
        response.put("message", "Order cancelled");
        return response;
    }
}