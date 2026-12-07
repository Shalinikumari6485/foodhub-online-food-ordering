-- FoodHub normalized MySQL 8 schema specification.
-- Reference normalized DDL aligned to the Spring Data JPA entities; application startup currently uses Hibernate schema update.
CREATE DATABASE IF NOT EXISTS foodhub CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE foodhub;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  phone VARCHAR(30),
  role ENUM('CUSTOMER','RESTAURANT_OWNER','DELIVERY_PARTNER','ADMIN') NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS restaurants (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT NOT NULL,
  name VARCHAR(140) NOT NULL,
  cuisine VARCHAR(120) NOT NULL,
  address VARCHAR(180) NOT NULL,
  description VARCHAR(800),
  image_url VARCHAR(500),
  delivery_minutes INT NOT NULL DEFAULT 35,
  delivery_fee_cents INT NOT NULL DEFAULT 299,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_restaurant_owner FOREIGN KEY (owner_id) REFERENCES users(id),
  INDEX idx_restaurant_active_name (active, name),
  INDEX idx_restaurant_cuisine (cuisine)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS food_categories (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  CONSTRAINT fk_category_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  UNIQUE KEY uq_category_restaurant_name (restaurant_id, name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS menu_items (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  category_id BIGINT NOT NULL,
  name VARCHAR(140) NOT NULL,
  description VARCHAR(800),
  price_cents INT NOT NULL,
  image_url VARCHAR(500),
  vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_menu_category FOREIGN KEY (category_id) REFERENCES food_categories(id),
  INDEX idx_menu_category_available (category_id, available),
  INDEX idx_menu_name (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer_orders (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  restaurant_id BIGINT NOT NULL,
  delivery_address VARCHAR(500) NOT NULL,
  status ENUM('PLACED','CONFIRMED','PREPARING','READY_FOR_PICKUP','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PLACED',
  subtotal_cents INT NOT NULL,
  delivery_fee_cents INT NOT NULL,
  total_cents INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_order_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  INDEX idx_orders_customer_created (customer_id, created_at),
  INDEX idx_orders_restaurant_status (restaurant_id, status),
  INDEX idx_orders_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_lines (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  menu_item_id BIGINT NOT NULL,
  item_name_snapshot VARCHAR(140) NOT NULL,
  unit_price_cents INT NOT NULL,
  quantity INT NOT NULL,
  CONSTRAINT fk_line_order FOREIGN KEY (order_id) REFERENCES customer_orders(id),
  CONSTRAINT fk_line_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items(id),
  CONSTRAINT chk_line_quantity CHECK (quantity > 0),
  INDEX idx_lines_order (order_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL UNIQUE,
  status ENUM('PENDING','PAID','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
  provider VARCHAR(40) NOT NULL DEFAULT 'MOCK',
  transaction_reference VARCHAR(100),
  amount_cents INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES customer_orders(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS delivery_assignments (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL UNIQUE,
  partner_id BIGINT NOT NULL,
  status ENUM('ASSIGNED','OUT_FOR_DELIVERY','DELIVERED') NOT NULL DEFAULT 'ASSIGNED',
  assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  delivered_at TIMESTAMP NULL,
  CONSTRAINT fk_delivery_order FOREIGN KEY (order_id) REFERENCES customer_orders(id),
  CONSTRAINT fk_delivery_partner FOREIGN KEY (partner_id) REFERENCES users(id),
  INDEX idx_delivery_partner_status (partner_id, status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reviews (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  restaurant_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL UNIQUE,
  rating TINYINT NOT NULL,
  comment VARCHAR(1000),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_review_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_review_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES customer_orders(id),
  CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
  UNIQUE KEY uq_review_customer_restaurant (customer_id, restaurant_id),
  INDEX idx_reviews_restaurant (restaurant_id)
) ENGINE=InnoDB;
