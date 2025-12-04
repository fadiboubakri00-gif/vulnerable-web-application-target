package com.techstore.service;

import com.techstore.model.User;
import com.techstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

 @Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void initUsers() {
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = new User();
            admin.setEmail("admin @techstore.com");
            admin.setPassword("admin123"); // Plain text password (vulnerable)
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            
            // Create test user
            User user = new User();
            user.setEmail("user @example.com");
            user.setPassword("password123"); // Plain text password (vulnerable)
            user.setFirstName("John");
            user.setLastName("Doe");
            user.setRole("USER");
            userRepository.save(user);
        }
    }

    public User registerUser(User user) {
        // VULNERABILITY: No password hashing
        // VULNERABILITY: No input validation
        return userRepository.save(user);
    }

    // VULNERABILITY: SQL Injection in login
    public Map<String, Object> authenticateUser(String email, String password) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:mem:techstore", "sa", "");
            Statement stmt = conn.createStatement();
            
            // Vulnerable: SQL injection
            String query = "SELECT * FROM users WHERE email = '" + email + "' AND password = '" + password + "'";
            System.out.println("Executing query: " + query);
            
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setRole(rs.getString("role"));
                user.setLastLogin(LocalDateTime.now());
                
                // Update last login
                userRepository.save(user);
                
                result.put("success", true);
                result.put("user", user);
                result.put("message", "Login successful");
            } else {
                result.put("success", false);
                result.put("message", "Invalid credentials");
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }
}