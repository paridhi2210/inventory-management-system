# Inventory & Order Management System

A RESTful backend application built using Java, Spring Boot and PostgreSQL to manage products, categories, inventory stock and customer orders.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- REST APIs
- Jakarta Bean Validation
- JUnit 5 and Mockito
- Swagger / OpenAPI

## Features

### 1. Product Management
- Create, retrieve, update and delete products.
- Validate product details.
- Associate products with categories.
- Retrieve product information along with category details.

### 2. Category Management
- Create, retrieve, update and delete categories.
- Prevent duplicate category names.
- Prevent deletion of categories containing assigned products.
- Validate category information.

### 3. Order Management
- Create orders containing multiple products.
- Calculate order totals using database product prices.
- Validate available inventory before accepting orders.
- Automatically reduce stock when an order is placed.
- Cancel existing orders.
- Restore stock when an order is cancelled.
- Prevent duplicate order cancellation.
- Prevent orders exceeding available stock.

### 4. Database and Transaction Management
- PostgreSQL database integration.
- Entity relationships using Spring Data JPA and Hibernate.
- One-to-many relationship between orders and order items.
- Many-to-one relationship between products and categories.
- Transactional order creation and cancellation.
- Pessimistic write locking for product stock operations.

### 5. Validation and Exception Handling
- Request and response DTOs.
- Jakarta Bean Validation.
- Centralised exception handling.
- Structured API error responses.
- Appropriate HTTP status codes.

### 6. Testing and Documentation
- JUnit 5 and Mockito tests.
- Swagger UI for interactive API documentation.

## Project Structure

```text
inventory-management/
│
├── src/main/java/com/inventory/inventory_management/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   ├── exception/
│   └── InventoryManagementApplication.java
│
├── src/main/resources/
│   └── application.properties
│
├── src/test/java/
│   └── com/inventory/inventory_management/
│
├── pom.xml
└── README.md
```

## API Endpoints

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Create product |
| GET | `/api/products` | Retrieve all products |
| GET | `/api/products/{id}` | Retrieve product by ID |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/categories` | Create category |
| GET | `/api/categories` | Retrieve all categories |
| GET | `/api/categories/{id}` | Retrieve category by ID |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create order |
| GET | `/api/orders` | Retrieve all orders |
| GET | `/api/orders/{id}` | Retrieve order by ID |
| PUT | `/api/orders/{id}/cancel` | Cancel order |

## Sample Order Request

```json
{
  "customerName": "John",
  "items": [
    {
      "productId": 4,
      "quantity": 2
    },
    {
      "productId": 5,
      "quantity": 3
    }
  ]
}
```

Product prices and order totals are calculated on the server using the stored product prices.

## Getting Started

### Prerequisites

- Java 21 or later
- PostgreSQL
- Maven
- Git

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd inventory-management
```

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE inventory_management;
```

### 3. Configure database credentials

Configure the following properties in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_management
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
```

Set the `DB_PASSWORD` environment variable to your PostgreSQL password before starting the application.

Never commit actual database passwords or credentials.

### 4. Build the project

```bash
mvn clean install
```

### 5. Run automated tests

```bash
mvn test
```

### 6. Start the application

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## Swagger API Documentation

Once the application starts, access:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Learning Outcomes

This project demonstrates practical implementation of:

- RESTful API development.
- Layered architecture using Controller, Service and Repository.
- Object-oriented programming.
- Spring Dependency Injection.
- Relational database management.
- Entity relationships and ORM.
- Transaction management.
- Inventory and order business logic.
- Input validation and exception handling.
- Unit testing with JUnit and Mockito.

---

**Project:** Inventory & Order Management System  
**Backend Developer Project**  
**Technologies:** Java, Spring Boot, PostgreSQL, Spring Data JPA, Hibernate, Maven
