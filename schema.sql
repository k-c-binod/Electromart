-- ═══════════════════════════════════════════════════════
--  ELECTROMART — MySQL Schema
--  Run this manually OR let Hibernate auto-create via ddl-auto=update
-- ═══════════════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS electromart
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE electromart;

-- ── USERS ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,
    role        ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    phone       VARCHAR(15),
    address     TEXT,
    city        VARCHAR(80),
    pincode     VARCHAR(10),
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- ── CATEGORIES ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL UNIQUE,
    description TEXT,
    icon        VARCHAR(10)
) ENGINE=InnoDB;

-- ── PRODUCTS ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS products (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(200)   NOT NULL,
    description     TEXT,
    price           DECIMAL(10,2)  NOT NULL,
    discount_price  DECIMAL(10,2),
    stock           INT            NOT NULL DEFAULT 0,
    brand           VARCHAR(100),
    image_url       TEXT,
    sku             VARCHAR(80),
    active          TINYINT(1)     NOT NULL DEFAULT 1,
    featured        TINYINT(1)     NOT NULL DEFAULT 0,
    category_id     BIGINT,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_products_category (category_id),
    INDEX idx_products_active (active),
    INDEX idx_products_brand (brand)
) ENGINE=InnoDB;

-- ── CARTS ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS carts (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ── CART ITEMS ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS cart_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id     BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    quantity    INT    NOT NULL DEFAULT 1,
    FOREIGN KEY (cart_id)    REFERENCES carts(id)    ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY uq_cart_product (cart_id, product_id)
) ENGINE=InnoDB;

-- ── ORDERS ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS orders (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number      VARCHAR(50)    NOT NULL UNIQUE,
    user_id           BIGINT         NOT NULL,
    total_amount      DECIMAL(10,2)  NOT NULL,
    status            ENUM('PENDING','CONFIRMED','PROCESSING','SHIPPED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    payment_status    ENUM('PENDING','PAID','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
    payment_method    VARCHAR(30),
    shipping_address  TEXT,
    shipping_city     VARCHAR(80),
    shipping_pincode  VARCHAR(10),
    shipping_phone    VARCHAR(15),
    notes             TEXT,
    created_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_orders_user   (user_id),
    INDEX idx_orders_status (status)
) ENGINE=InnoDB;

-- ── ORDER ITEMS ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS order_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT         NOT NULL,
    product_id  BIGINT         NOT NULL,
    quantity    INT            NOT NULL,
    price       DECIMAL(10,2)  NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ═══════════════════════════════════════════════════════
--  SEED DATA  (optional — DataInitializer.java does this too)
-- ═══════════════════════════════════════════════════════

-- Admin user  (password: admin123)
INSERT IGNORE INTO users (name, email, password, role, phone, created_at) VALUES
('Admin User', 'admin@electromart.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', -- bcrypt of "admin123"
 'ADMIN', '9999999999', NOW());

-- Regular user  (password: user123)
INSERT IGNORE INTO users (name, email, password, role, phone, created_at) VALUES
('John Doe', 'user@electromart.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
 'USER', '8888888888', NOW());
