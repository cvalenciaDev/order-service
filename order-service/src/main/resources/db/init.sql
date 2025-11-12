-- Script de inicialización de la base de datos Order Service
-- Ejecutar manualmente si es necesario

CREATE DATABASE IF NOT EXISTS order_db;

USE order_db;

-- Tabla de órdenes
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    date DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de items de orden
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    product_name VARCHAR(200),
    product_size VARCHAR(100),
    product_colour VARCHAR(50),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Datos de ejemplo (opcional)
INSERT INTO orders (user_id, total, date, status, notes, created_at, updated_at) VALUES
(1, 1500.00, NOW(), 'PENDING', 'Pedido de prueba', NOW(), NOW()),
(1, 2300.50, DATE_SUB(NOW(), INTERVAL 5 DAY), 'DELIVERED', 'Pedido entregado', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(2, 890.00, DATE_SUB(NOW(), INTERVAL 2 DAY), 'PROCESSING', 'En proceso', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

INSERT INTO order_items (order_id, product_id, quantity, price, product_name, product_size, product_colour) VALUES
(1, 1, 2, 500.00, 'Producto A', 'M', 'Azul'),
(1, 2, 1, 500.00, 'Producto B', 'L', 'Rojo'),
(2, 3, 3, 766.83, 'Producto C', 'S', 'Verde'),
(3, 1, 1, 890.00, 'Producto A', 'XL', 'Negro');
