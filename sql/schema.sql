-- MySQL 8 schema for POS Preloved Fashion
-- No seed data

CREATE DATABASE IF NOT EXISTS pos_preloved CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pos_preloved;

-- 1) user table
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(100) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `name` VARCHAR(150) NOT NULL,
  `role` ENUM('OWNER','STAFF') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2) item (produk preloved)
CREATE TABLE IF NOT EXISTS `item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(200) NOT NULL,
  `category` ENUM('DRESS','BLOUSE','CARDIGAN','OUTER','T_SHIRT','PANTS','BAG') NOT NULL,
  `size` ENUM('S','M','L','FREE_SIZE') NOT NULL,
  `condition` ENUM('LIKE_NEW','VERY_GOOD','GOOD') NOT NULL,
  `price` DECIMAL(15,2) NOT NULL,
  `status` ENUM('AVAILABLE','SOLD') NOT NULL DEFAULT 'AVAILABLE',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3) transaction_header
CREATE TABLE IF NOT EXISTS `transaction_header` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `invoice_number` VARCHAR(50) NOT NULL UNIQUE,
  `datetime` DATETIME NOT NULL,
  `total` DECIMAL(15,2) NOT NULL,
  `payment` DECIMAL(15,2) NOT NULL,
  `change_amount` DECIMAL(15,2) NOT NULL,
  `user_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_txh_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4) transaction_detail
CREATE TABLE IF NOT EXISTS `transaction_detail` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `transaction_id` BIGINT NOT NULL,
  `item_id` BIGINT NOT NULL,
  `qty` INT NOT NULL,
  `price` DECIMAL(15,2) NOT NULL,
  `subtotal` DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_txd_header` FOREIGN KEY (`transaction_id`) REFERENCES `transaction_header`(`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_txd_item` FOREIGN KEY (`item_id`) REFERENCES `item`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
