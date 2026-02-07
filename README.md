# Item Management REST API

A simple Spring Boot application that provides RESTful API endpoints for managing items in a database. This project demonstrates basic CRUD operations with proper exception handling and validation.

## Features

- ✅ Get item details by ID
- ✅ Insert new items with validation
- ✅ Global exception handling
- ✅ RESTful API design
- ✅ Spring Data JPA integration
- ✅ Request validation using Jakarta Validation

## Tech Stack

- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA**
- **Jakarta Validation**
- **MySQL/H2 Database** (configurable)
- **Maven**

## Project Structure

```
project-root/
├── src/
│   ├── main/
│   │   ├── java/com/demo/
│   │   │   ├── controller/
│   │   │   │   └── DemoController.java
│   │   │   ├── service/
│   │   │   │   └── ItemService.java
│   │   │   ├── repository/
│   │   │   │   └── ItemRepo.java
│   │   │   ├── entity/
│   │   │   │   └── Items.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ItemNotFoundException.java
│   │   │   └── Application.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
├── Dockerfile
└── README.md
```

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17 or higher**
- **Maven 3.6 or higher**
- **Git** (optional)
- **Docker & Docker Compose** (for containerized deployment)
- **MySQL** (if using MySQL database) or use H2 for in-memory testing

## Installation & Local Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd item-management-api
```

### 2. Configure Database

Edit `src/main/resources/application.properties`:

**For H2 (In-Memory - Development):**
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
```

**For MySQL (Production):**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/item_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
server.port=8080
```

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Get Item Details by ID

**Endpoint:**
```
GET /order/{id}
```

**Description:** Retrieves an item by its ID

**Path Parameters:**
- `id` (Integer, required): The item ID

**Example Request:**
```bash
curl -X GET http://localhost:8080/order/1
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "quantity": 10
}
```

**Error Response (404 Not Found):**
```json
"Item not found with id: 999"
```

---

### 2. Insert New Item

**Endpoint:**
```
POST /items
```

**Description:** Creates a new item in the database

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Smartphone",
  "description": "Latest smartphone model",
  "price": 699.99,
  "quantity": 15
}
```

**Example Request:**
```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Smartphone",
    "description": "Latest smartphone model",
    "price": 699.99,
    "quantity": 15
  }'
```

**Success Response (200 OK):**
```json
"Inserted Successfully"
```

**Validation Error (400 Bad Request):**
```json
"Validation failed: Name is required"
```

---

## Testing with cURL

```bash
# Get item by ID
curl -X GET http://localhost:8080/order/1

# Add new item
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Tablet",
    "description": "10-inch tablet",
    "price": 299.99,
    "quantity": 20
  }'

# Test non-existent item (should return 404)
curl -X GET http://localhost:8080/order/999
```

## Docker Deployment

### Build Docker Image

```bash
docker build -t item-management-api:1.0 .
```

### Run with Docker

```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/item_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  item-management-api:1.0
```

### Run with Docker Compose

Create a `docker-compose.yml` file:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: password
      MYSQL_DATABASE: item_db
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/item_db
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: password
      SPRING_JPA_HIBERNATE_DDL_AUTO: update
    depends_on:
      - mysql

volumes:
  mysql_data:
```

Run with:
```bash
docker-compose up
```

## Important Implementation Details

### Controller (DemoController)
- **GET /order/{id}**: Retrieves item by ID using Spring PathVariable
- **POST /items**: Inserts new item with `@Valid` annotation for input validation
- Returns `ResponseEntity<Items>` for GET request
- Returns String message for POST request

### Service (ItemService)
- **getDetails()**: Fetches item from repository, throws `ItemNotFoundException` if not found
- **insertItems()**: Saves item and returns success/failure message
- Contains business logic and exception handling

### Repository (ItemRepo)
- Extends `JpaRepository<Items, Integer>` for CRUD operations
- Provides built-in methods: `findById()`, `save()`, `delete()`, `findAll()`

### Exception Handling (GlobalExceptionHandler)
- `@RestControllerAdvice` enables global exception handling
- Catches `RuntimeException` and `ItemNotFoundException`
- Returns HTTP 404 with error message
- Provides consistent error response format

### Entity (Items)
- JPA entity mapped to database table
- Should have validation annotations like `@NotNull`, `@NotBlank` on fields

## Entity Example (Items.java)

```java
package com.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "items")
public class Items {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @NotNull(message = "Price is required")
    private Double price;
    
    @NotNull(message = "Quantity is required")
    private Integer quantity;
    
    // Constructors, Getters, Setters
    public Items() {}
    
    public Items(String name, String description, Double price, Integer quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }
    
    // Getters and Setters...
}
```

## Properties Configuration

**application.properties:**

```properties
# Server Configuration
server.port=8080
spring.application.name=item-management-api

# Database Configuration (MySQL)
spring.datasource.url=jdbc:mysql://localhost:3306/item_db
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Logging
logging.level.com.demo=DEBUG
```

## Dependencies (pom.xml)

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>

    <!-- Jakarta Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- H2 Database (for testing) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

## Error Handling

The application handles the following errors:

| Error | Status Code | Response |
|-------|------------|----------|
| Item not found | 404 | `"Item not found with id: {id}"` |
| Validation failure | 400 | Validation error messages |
| Database error | 500 | Internal server error message |

## Troubleshooting

### Issue: Port 8080 already in use
**Solution:**
```bash
# Change port in application.properties
server.port=8081
```

### Issue: Database connection refused
**Solution:**
- Ensure MySQL is running
- Check database URL, username, and password in `application.properties`
- Verify database exists: `CREATE DATABASE item_db;`

### Issue: Validation errors on POST request
**Solution:**
- Ensure all required fields are provided in request body
- Check field values meet validation constraints
- Refer to validation messages in error response

## Future Enhancements

1. Add pagination and filtering to GET endpoints
2. Implement UPDATE endpoint
3. Add DELETE endpoint
4. Integrate Swagger/OpenAPI for API documentation
5. Add unit and integration tests
6. Implement authentication and authorization
7. Add logging with SLF4J
8. Database migrations with Flyway/Liquibase

## Support

For questions or issues, please contact: **pranaykusuma20@gmail.com/9493377617**

---

**Version:** 1.0.0  
**Author:** Pranay Kusuma  
**Last Updated:** 2026-02-07