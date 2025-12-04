package com.techstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

 @SpringBootApplication
public class TechStoreApplication {

    // Database connection details in code (vulnerable pattern)
    private static final String DB_URL = "jdbc:h2:mem:techstore";
    private static final String DB_USER = "admin";
    private static final String DB_PASS = "TechStore2024!";
    
    // API keys in code (vulnerable pattern)
    private static final String STRIPE_API_KEY = "sk_test_4eC39HqLyjWDarjtT1zdp7dc";
    private static final String AWS_ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
    private static final String AWS_SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  TechStore - Online Electronics Store");
        System.out.println("  Version 1.0.0");
        System.out.println("==============================================");
        
        SpringApplication.run(TechStoreApplication.class, args);
        
        System.out.println("\nApplication started successfully!");
        System.out.println("Access the store at: http://localhost:8080");
        System.out.println("Admin panel at: http://localhost:8080/admin");
        System.out.println("==============================================\n");
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins("*");
            }
        };
    }
}
