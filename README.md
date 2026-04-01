# ⚡ ElectroMart — Full Stack E-Commerce Application

A production-ready electronics e-commerce platform built with **Spring Boot 3**, **Thymeleaf**, **MySQL**, and **JWT authentication**.

---

## 🚀 Tech Stack

| Layer        | Technology                              |
|--------------|-----------------------------------------|
| Backend      | Spring Boot 3.2, Spring Security 6      |
| Frontend     | Thymeleaf, HTML5, CSS3, Vanilla JS      |
| Database     | MySQL 8+                                |
| Auth         | JWT (stored in HttpOnly cookies)        |
| ORM          | Spring Data JPA / Hibernate             |
| Build        | Maven                                   |
| Java Version | Java 17+                                |

---

## 📁 Project Structure

```
electromart/
├── src/main/
│   ├── java/com/electromart/
│   │   ├── ElectroMartApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java       # Spring Security + JWT filter chain
│   │   │   └── DataInitializer.java      # Seeds DB with demo data on startup
│   │   ├── controller/
│   │   │   ├── HomeController.java       # Home, product list, product detail
│   │   │   ├── AuthController.java       # Login, Register, Logout
│   │   │   ├── CartController.java       # Cart CRUD
│   │   │   ├── OrderController.java      # Checkout & order history
│   │   │   ├── ProfileController.java    # User profile
│   │   │   └── AdminController.java      # Admin dashboard (ADMIN role)
│   │   ├── dto/
│   │   │   ├── AuthDto.java              # LoginRequest, RegisterRequest
│   │   │   └── CheckoutDto.java          # Checkout form
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── Category.java
│   │   │   ├── Product.java
│   │   │   ├── Cart.java / CartItem.java
│   │   │   └── Order.java / OrderItem.java
│   │   ├── repository/                   # Spring Data JPA repos
│   │   ├── security/
│   │   │   ├── JwtUtil.java              # JWT generate / validate
│   │   │   ├── JwtAuthenticationFilter.java  # Reads JWT from cookie
│   │   │   └── CustomUserDetailsService.java
│   │   └── service/
│   │       ├── AuthService.java
│   │       ├── ProductService.java
│   │       ├── CartService.java
│   │       ├── OrderService.java
│   │       └── UserService.java
│   └── resources/
│       ├── application.properties
│       ├── static/
│       │   ├── css/main.css              # Dark tech theme
│       │   ├── css/admin.css             # Admin panel styles
│       │   └── js/main.js
│       └── templates/
│           ├── index.html                # Homepage
│           ├── profile.html
│           ├── fragments/
│           │   ├── navbar.html
│           │   └── footer.html
│           ├── auth/
│           │   ├── login.html
│           │   └── register.html
│           ├── product/
│           │   ├── list.html             # Products with filters
│           │   └── detail.html
│           ├── cart/
│           │   └── view.html
│           ├── order/
│           │   ├── checkout.html
│           │   ├── list.html
│           │   └── detail.html
│           └── admin/
│               ├── sidebar.html          # Reusable sidebar fragment
│               ├── dashboard.html
│               ├── products.html
│               ├── product-form.html
│               ├── categories.html
│               ├── orders.html
│               ├── order-detail.html
│               └── users.html
├── schema.sql                            # MySQL DDL (optional)
└── pom.xml
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+

### 2. Database Setup

```sql
CREATE DATABASE electromart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Or run the provided `schema.sql`:
```bash
mysql -u root -p < schema.sql
```

### 3. Configure `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/electromart?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

jwt.secret=electromart-super-secret-jwt-key-2024-change-in-production
```

### 4. Build & Run

```bash
cd electromart
mvn clean install
mvn spring-boot:run
```

Visit: **http://localhost:8080**

---

## 👤 Demo Credentials

| Role  | Email                     | Password  |
|-------|---------------------------|-----------|
| Admin | admin@electromart.com     | admin123  |
| User  | user@electromart.com      | user123   |

> These are auto-created by `DataInitializer.java` on first startup.

---

## 🔑 JWT Authentication Flow

```
User logs in via POST /auth/login
       ↓
Spring Security authenticates credentials
       ↓
JwtUtil generates signed JWT token
       ↓
Token stored in HttpOnly cookie (electromart_jwt)
       ↓
Every subsequent request:
  JwtAuthenticationFilter reads cookie
  → validates token
  → sets SecurityContext
       ↓
Protected routes require valid JWT
Admin routes require ROLE_ADMIN
```

---

## 🛍️ Features

### Customer
- ✅ Register / Login with JWT (HttpOnly cookie)
- ✅ Browse products with category, price, brand filters
- ✅ Search products
- ✅ Product detail page with quantity selector
- ✅ Shopping cart (add, update quantity, remove)
- ✅ Checkout with shipping details & payment method
- ✅ Order history with status tracking
- ✅ Order detail with progress tracker
- ✅ Profile management

### Admin Panel (`/admin`)
- ✅ Dashboard with revenue, order, user, product stats
- ✅ Product management (add, edit, delete, toggle featured)
- ✅ Category management (add, delete)
- ✅ Order management (view all, update status)
- ✅ User management (view all, delete)

---

## 📦 API Endpoints (MVC)

| Method | URL                        | Access        | Description           |
|--------|----------------------------|---------------|-----------------------|
| GET    | /                          | Public        | Homepage              |
| GET    | /products                  | Public        | Product listing       |
| GET    | /products/{id}             | Public        | Product detail        |
| GET    | /search?query=             | Public        | Search products       |
| POST   | /auth/login                | Public        | Login → set JWT cookie|
| POST   | /auth/register             | Public        | Register new user     |
| GET    | /auth/logout               | Public        | Clear JWT cookie      |
| GET    | /cart                      | Authenticated | View cart             |
| POST   | /cart/add                  | Authenticated | Add to cart           |
| POST   | /cart/update               | Authenticated | Update quantity       |
| POST   | /cart/remove               | Authenticated | Remove from cart      |
| GET    | /checkout                  | Authenticated | Checkout page         |
| POST   | /checkout                  | Authenticated | Place order           |
| GET    | /orders                    | Authenticated | My orders             |
| GET    | /orders/{id}               | Authenticated | Order detail          |
| GET    | /profile                   | Authenticated | Profile page          |
| POST   | /profile/update            | Authenticated | Update profile        |
| GET    | /admin                     | ADMIN         | Dashboard             |
| GET    | /admin/products            | ADMIN         | Product list          |
| GET    | /admin/products/new        | ADMIN         | Add product form      |
| POST   | /admin/products/save       | ADMIN         | Save product          |
| POST   | /admin/products/{id}/delete| ADMIN         | Delete product        |
| GET    | /admin/categories          | ADMIN         | Categories            |
| GET    | /admin/orders              | ADMIN         | All orders            |
| POST   | /admin/orders/{id}/status  | ADMIN         | Update order status   |
| GET    | /admin/users               | ADMIN         | All users             |

---

## 🎨 UI Theme

- **Dark tech aesthetic** with cyan accent (`#00d4ff`)
- **Fonts**: Syne (headings) + DM Sans (body)
- Glassmorphism navbar, gradient hero
- Responsive — mobile-first

---

## 🔒 Security Notes

- JWT stored in `HttpOnly` cookies (XSS-safe)
- Passwords hashed with BCrypt
- CSRF disabled for stateless JWT routes; active on form routes
- Admin routes protected by `hasRole('ADMIN')`
- Change `jwt.secret` in production!

---

## 📝 Customization

### Add a new product category
Go to `/admin/categories` and add via the form. The emoji icon shows on homepage.

### Change JWT expiration
In `application.properties`:
```properties
jwt.expiration=86400000   # milliseconds (default: 24 hours)
```

### Enable HTTPS / Secure cookies
In `AuthService.java`:
```java
cookie.setSecure(true);   // change false → true
```

---

## 🐛 Troubleshooting

| Issue | Fix |
|-------|-----|
| DB connection refused | Check MySQL is running and credentials are correct |
| White label error page | Check console for missing bean or template errors |
| Login not working | Ensure `DataInitializer` ran and users were created |
| Images not loading | External Unsplash URLs require internet; swap for local images if offline |

---

Built with ❤️ using Spring Boot + Thymeleaf + MySQL
