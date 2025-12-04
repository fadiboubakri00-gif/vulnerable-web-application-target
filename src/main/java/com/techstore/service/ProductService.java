package com.techstore.service;

import com.techstore.model.Product;
import com.techstore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

 @Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @PostConstruct
    public void initProducts() {
        if (productRepository.count() == 0) {
            // Initialize with sample products
            createProduct("iPhone 15 Pro", "Latest Apple smartphone with A17 chip", new BigDecimal("999.99"), 50, "Smartphones", "Apple", "https://via.placeholder.com/300x300?text=iPhone+15+Pro");
            createProduct("Samsung Galaxy S24", "Premium Android smartphone", new BigDecimal("899.99"), 30, "Smartphones", "Samsung", "https://via.placeholder.com/300x300?text=Galaxy+S24");
            createProduct("MacBook Pro 16\"", "Professional laptop for creators", new BigDecimal("2499.99"), 15, "Laptops", "Apple", "https://via.placeholder.com/300x300?text=MacBook+Pro");
            createProduct("Dell XPS 15", "Windows laptop for professionals", new BigDecimal("1799.99"), 20, "Laptops", "Dell", "https://via.placeholder.com/300x300?text=Dell+XPS");
            createProduct("Sony WH-1000XM5", "Noise cancelling headphones", new BigDecimal("399.99"), 40, "Audio", "Sony", "https://via.placeholder.com/300x300?text=Sony+Headphones");
            createProduct("AirPods Pro", "Wireless earbuds with ANC", new BigDecimal("249.99"), 60, "Audio", "Apple", "https://via.placeholder.com/300x300?text=AirPods+Pro");
            createProduct("iPad Air", "Versatile tablet for work and play", new BigDecimal("599.99"), 25, "Tablets", "Apple", "https://via.placeholder.com/300x300?text=iPad+Air");
            createProduct("Samsung Tab S9", "Android tablet with S Pen", new BigDecimal("729.99"), 18, "Tablets", "Samsung", "https://via.placeholder.com/300x300?text=Tab+S9");
            createProduct("Apple Watch Series 9", "Advanced smartwatch", new BigDecimal("399.99"), 35, "Wearables", "Apple", "https://via.placeholder.com/300x300?text=Watch+S9");
            createProduct("LG 55\" OLED TV", "4K OLED television", new BigDecimal("1499.99"), 10, "TVs", "LG", "https://via.placeholder.com/300x300?text=LG+OLED");
        }
    }

    private void createProduct(String name, String description, BigDecimal price, int stock, String category, String brand, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        product.setImageUrl(imageUrl);
        product.setRating(4.5);
        product.setReviewCount(0);
        productRepository.save(product);
    }

    // VULNERABILITY: SQL Injection in search
    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        try {
            Connection conn = DriverManager.getConnection("jdbc:h2:mem:techstore", "sa", "");
            Statement stmt = conn.createStatement();
            
            // Vulnerable: Direct string concatenation
            String query = "SELECT * FROM products WHERE name LIKE '%" + keyword + "%' OR description LIKE '%" + keyword + "%'";
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getLong("id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setStock(rs.getInt("stock"));
                p.setCategory(rs.getString("category"));
                p.setBrand(rs.getString("brand"));
                p.setImageUrl(rs.getString("image_url"));
                p.setRating(rs.getDouble("rating"));
                products.add(p);
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
