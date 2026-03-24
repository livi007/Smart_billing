CREATE DATABASE IF NOT EXISTS `Smart Inventory & Billing System`;

USE `Smart Inventory & Billing System`;

CREATE TABLE IF NOT EXISTS `Products` (
    `product_id` INT AUTO_INCREMENT PRIMARY KEY,
    `sku` VARCHAR(50) NOT NULL UNIQUE,
    `product_name` VARCHAR(255) NOT NULL,
    `category` VARCHAR(100),
    `unit_price` DECIMAL(10, 2) NOT NULL,
    `reorder_level` INT NOT NULL DEFAULT 0
);
