# TechStore - Online Electronics Store

⚠️ **WARNING: This application contains intentional security vulnerabilities for testing purposes only.**

## Overview

TechStore is a realistic e-commerce web application built with Spring Boot that simulates an online electronics store. It contains common security vulnerabilities that occur in real-world applications, making it perfect for testing security analysis tools like **javashild**.

## Features

- **Product Catalog** - Browse electronics by category
- **Search Functionality** - Search for products (vulnerable to SQL injection)
- **User Authentication** - Login and registration system (vulnerable)
- **Shopping Cart** - Add products to cart
- **User Profiles** - Manage personal information (vulnerable to IDOR)
- **Admin Panel** - Manage products and orders (no authentication)
- **Product Reviews** - Leave reviews (vulnerable to XSS)
- **Order Management** - Track orders

## Security Vulnerabilities Included

### 1. SQL Injection
- **Location**: Product search (`/search`), User login (`/login`)
- **Description**: Direct string concatenation in SQL queries
- **Test**: Try searching for `' OR '1'='1--` or login with `admin'--`

### 2. Cross-Site Scripting (XSS)
- **Location**: Product reviews, User profile display
- **Description**: No HTML sanitization of user input
- **Test**: Post a review with `<script>alert('XSS')</script>`

### 3. Insecure Direct Object Reference (IDOR)
- **Location**: `/profile/{id}`, `/order/{id}`
- **Description**: No authorization checks for viewing other users' data
- **Test**: Change user ID in URL to view other profiles

### 4. Missing Authentication
- **Location**: `/admin` panel
- **Description**: Admin panel accessible without authentication
- **Test**: Navigate to `/admin` without logging in

### 5. Mass Assignment
- **Location**: User registration (`/register`)
- **Description**: Accepts all fields including `role`
- **Test**: Use browser DevTools to change hidden role field to "ADMIN"

### 6. Hardcoded Credentials
- **Location**: `TechStoreApplication.java`
- **Description**: API keys and database credentials in source code
- **Files**: Check main application class

### 7. Weak Password Storage
- **Location**: User authentication
- **Description**: Passwords stored in plain text
- **Database**: Check H2 console at `/h2-console`

### 8. Command Injection
- **Location**: `/admin/system/ping`
- **Description**: Executes system commands without validation
- **Test**: Try `localhost; ls -la` or `localhost && dir`

### 9. Information Disclosure
- **Location**: `/admin/system/info`, Stack traces
- **Description**: Exposes system information and detailed errors
- **Test**: View system info endpoint

### 10. Unrestricted File Upload
- **Location**: `/products/{id}/upload-image`
- **Description**: No file type or size validation
- **Test**: Upload executable files

### 11. Path Traversal
- **Location**: `/documents/download`
- **Description**: No path validation in file downloads
- **Test**: Try `../../../../etc/passwd`

### 12. Sensitive Data Exposure
- **Location**: User profiles, Database
- **Description**: Credit card numbers stored in plain text
- **Database**: Check users table in H2 console

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- Modern web browser

## Installation & Running

### Build the Application
```bash
mvn clean install
```

### Run the Application
```bash
mvn spring-boot:run
```

The application will be accessible at `http://localhost:8080`.
The H2 console will be accessible at `http://localhost:8080/h2-console` (use JDBC URL `jdbc:h2:mem:techstore`, username `sa`, password empty).
The admin panel will be accessible at `http://localhost:8080/admin`.