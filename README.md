# 🍽️ Restaurant Management System

A backend system for managing restaurant operations — menu, orders, tables, customers, and staff — built with **Spring Boot**.

## ✨ Features

- **Menu Management** — CRUD for categories and menu items (price, description, availability)
- **Order Management** — create, update, and track orders (Pending → Preparing → Served → Paid)
- **Table Management** — table status and reservations
- **User & Role Management** — Admin, Waiter, Chef, Customer
- **Authentication & Authorization** — Spring Security with JWT
- **Validation & Global Exception Handling**
- **API Documentation** — Swagger / OpenAPI

> Edit this list to match what your project actually implements.

## 🛠️ Tech Stack

| Layer          | Technology                     |
|----------------|--------------------------------|
| Language       | Java 17                        |
| Framework      | Spring Boot 3.x                |
| Persistence    | Spring Data JPA (Hibernate)    |
| Database       | PostgreSQL                     |
| Security       | Spring Security + JWT          |
| Build Tool     | Maven                          |
| API Docs       | springdoc-openapi (Swagger UI) |
| Utilities      | Lombok, MapStruct (optional)   |

## 📁 Project Structure

```
src/main/java/com/example/restaurant
├── config          # Security, Swagger, and app configuration
├── controller      # REST controllers
├── dto             # Request/Response objects
├── entity          # JPA entities
├── exception       # Custom exceptions & global handler
├── repository      # Spring Data repositories
├── service         # Business logic
└── RestaurantApplication.java
```

## 🚀 Getting Started

### Prerequisites

- JDK 17+
- Maven 3.8+
- PostgreSQL 14+

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>
```

### 2. Create the database

```sql
CREATE DATABASE restaurant_db;
```

### 3. Configure the application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/restaurant_db
spring.datasource.username=YOUR_DB_USER
spring.datasource.password=YOUR_DB_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.show-sql=true

jwt.secret=YOUR_SECRET_KEY
jwt.expiration=86400000
```

> ⚠️ Never commit real passwords or secrets. Use environment variables or a local profile.

### 4. Run the application

```bash
mvn spring-boot:run
```

The app starts at **http://localhost:8080**

## 📖 API Documentation

Once the app is running, open Swagger UI:

```
http://localhost:8080/swagger-ui/index.html
```

### Sample Endpoints

| Method | Endpoint                | Description            | Role          |
|--------|-------------------------|------------------------|---------------|
| POST   | `/api/auth/login`       | Login & get JWT        | Public        |
| GET    | `/api/menu`             | List menu items        | Public        |
| POST   | `/api/menu`             | Add menu item          | Admin         |
| POST   | `/api/orders`           | Create an order        | Customer/Waiter |
| PATCH  | `/api/orders/{id}/status` | Update order status  | Chef/Waiter   |
| GET    | `/api/tables`           | List tables            | Waiter/Admin  |

## 🧪 Running Tests

```bash
mvn test
```

## 🗺️ Roadmap

- [ ] Online payment integration
- [ ] Real-time order notifications (WebSocket)
- [ ] Reports & analytics dashboard
- [ ] Docker support

## 🤝 Contributing

1. Fork the project
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m "Add amazing feature"`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 👥 Team

- **Name** — [@github-username](https://github.com/github-username)

## 📄 License

This project is licensed under the MIT License.
