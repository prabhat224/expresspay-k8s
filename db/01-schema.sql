-- MySQL dump 10.13  Distrib 9.6.0, for macos26.2 (arm64)
--
-- Host: localhost    Database: expresspay_v2
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `expresspay_v2`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `expresspay_v2` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `expresspay_v2`;

--
-- Table structure for table `gateway_payment_method`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gateway_payment_method` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `payment_gateway_id` bigint NOT NULL,
  `payment_method_id` bigint NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gateway_method` (`payment_gateway_id`,`payment_method_id`),
  KEY `idx_gpm_method` (`payment_method_id`),
  CONSTRAINT `fk_gpm_gateway` FOREIGN KEY (`payment_gateway_id`) REFERENCES `payment_gateway` (`id`),
  CONSTRAINT `fk_gpm_method` FOREIGN KEY (`payment_method_id`) REFERENCES `payment_method` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `merchant_account`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_account` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` varchar(40) NOT NULL,
  `merchant_name` varchar(150) NOT NULL,
  `webhook_url` varchar(500) DEFAULT NULL,
  `encryption_key_id` bigint NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_id` (`merchant_id`),
  KEY `fk_merchant_encryption_key` (`encryption_key_id`),
  CONSTRAINT `fk_merchant_encryption_key` FOREIGN KEY (`encryption_key_id`) REFERENCES `merchant_encryption_keys` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `merchant_encryption_keys`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_encryption_keys` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `kms_key_id` varchar(255) NOT NULL,
  `encrypted_data_key` varbinary(512) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `merchant_gateway_account`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_gateway_account` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `mga_id` varchar(40) NOT NULL,
  `merchant_account_id` bigint NOT NULL,
  `payment_gateway_id` bigint NOT NULL,
  `account_name` varchar(150) NOT NULL,
  `encrypted_credentials` varbinary(2048) NOT NULL,
  `supported_payment_methods` json NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mga_id` (`mga_id`),
  UNIQUE KEY `uk_mga_merchant_gateway_name` (`merchant_account_id`,`payment_gateway_id`,`account_name`),
  KEY `idx_mga_gateway` (`payment_gateway_id`),
  CONSTRAINT `fk_mga_gateway` FOREIGN KEY (`payment_gateway_id`) REFERENCES `payment_gateway` (`id`),
  CONSTRAINT `fk_mga_merchant` FOREIGN KEY (`merchant_account_id`) REFERENCES `merchant_account` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `merchant_keys`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_keys` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_account_id` bigint NOT NULL,
  `key_prefix` varchar(20) NOT NULL,
  `key_hash` binary(32) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key_prefix` (`key_prefix`),
  KEY `idx_keys_merchant` (`merchant_account_id`),
  CONSTRAINT `fk_keys_merchant` FOREIGN KEY (`merchant_account_id`) REFERENCES `merchant_account` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `merchant_orders`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` varchar(100) NOT NULL,
  `merchant_account_id` bigint NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `currency` varchar(3) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'NEW',
  `payment_method_type` varchar(30) DEFAULT NULL,
  `payment_method` varchar(30) DEFAULT NULL,
  `return_url` varchar(1000) NOT NULL,
  `metadata` json DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_merchant_order` (`merchant_account_id`,`order_id`),
  KEY `idx_order_merchant_created` (`merchant_account_id`,`created_at`),
  CONSTRAINT `fk_order_merchant` FOREIGN KEY (`merchant_account_id`) REFERENCES `merchant_account` (`id`),
  CONSTRAINT `chk_order_amount` CHECK ((`amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_event`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_event` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `event_uuid` varchar(36) NOT NULL,
  `merchant_account_id` bigint NOT NULL,
  `transaction_id` bigint NOT NULL,
  `event_status` varchar(30) NOT NULL,
  `webhook_url` varchar(500) NOT NULL,
  `payload` json NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `attempts` int NOT NULL DEFAULT '0',
  `next_attempt_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `last_response_code` int DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_event_uuid` (`event_uuid`),
  UNIQUE KEY `uk_event_txn_status` (`transaction_id`,`event_status`),
  KEY `idx_event_due` (`status`,`next_attempt_at`),
  KEY `fk_event_merchant` (`merchant_account_id`),
  CONSTRAINT `fk_event_merchant` FOREIGN KEY (`merchant_account_id`) REFERENCES `merchant_account` (`id`),
  CONSTRAINT `fk_event_txn` FOREIGN KEY (`transaction_id`) REFERENCES `transaction_detail` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_gateway`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_gateway` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `gateway_code` varchar(30) NOT NULL,
  `gateway_name` varchar(100) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gateway_code` (`gateway_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_method`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_method` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `payment_method_type_id` bigint NOT NULL,
  `method_code` varchar(30) NOT NULL,
  `method_name` varchar(100) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_method_code` (`method_code`),
  KEY `idx_method_type` (`payment_method_type_id`),
  CONSTRAINT `fk_method_type` FOREIGN KEY (`payment_method_type_id`) REFERENCES `payment_method_type` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_method_type`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_method_type` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type_code` varchar(30) NOT NULL,
  `type_name` varchar(100) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tracking_info`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tracking_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `transaction_id` bigint NOT NULL,
  `metadata` json NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tracking_txn` (`transaction_id`),
  CONSTRAINT `fk_tracking_txn` FOREIGN KEY (`transaction_id`) REFERENCES `transaction_detail` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `transaction_detail`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaction_detail` (
  `transaction_id` bigint NOT NULL AUTO_INCREMENT,
  `transaction_uuid` varchar(36) NOT NULL,
  `order_id` varchar(100) NOT NULL,
  `merchant_account_id` bigint NOT NULL,
  `payment_method_type` varchar(30) NOT NULL,
  `payment_method` varchar(30) NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `currency` varchar(3) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `gateway_transaction_id` varchar(150) DEFAULT NULL,
  `failure_code` varchar(50) DEFAULT NULL,
  `failure_message` varchar(255) DEFAULT NULL,
  `redirect_url` varchar(1000) DEFAULT NULL,
  `idempotency_key` varchar(100) NOT NULL,
  `expires_at` datetime(3) NOT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`transaction_id`),
  UNIQUE KEY `uk_txn_uuid` (`transaction_uuid`),
  UNIQUE KEY `uk_txn_idempotency` (`merchant_account_id`,`idempotency_key`),
  KEY `idx_txn_merchant_order` (`merchant_account_id`,`order_id`),
  KEY `idx_txn_gateway_ref` (`gateway_transaction_id`),
  KEY `idx_txn_status_expiry` (`status`,`expires_at`),
  CONSTRAINT `fk_txn_order` FOREIGN KEY (`merchant_account_id`, `order_id`) REFERENCES `merchant_orders` (`merchant_account_id`, `order_id`),
  CONSTRAINT `chk_txn_amount` CHECK ((`amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Current Database: `pg_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `pg_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `pg_db`;

--
-- Table structure for table `pg_account`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pg_account` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `api_key` varchar(64) NOT NULL,
  `secret_hash` binary(32) NOT NULL,
  `webhook_secret` varchar(128) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pg_api_key` (`api_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pg_payment`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pg_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `pg_payment_id` varchar(40) NOT NULL,
  `pg_account_id` bigint NOT NULL,
  `reference_id` bigint NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `currency` varchar(3) NOT NULL,
  `order_snapshot` json NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `card_last4` varchar(4) DEFAULT NULL,
  `card_brand` varchar(30) DEFAULT NULL,
  `callback_url` varchar(1000) NOT NULL,
  `return_url` varchar(1000) NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pg_payment_id` (`pg_payment_id`),
  UNIQUE KEY `uk_pg_account_reference` (`pg_account_id`,`reference_id`),
  CONSTRAINT `fk_pg_payment_account` FOREIGN KEY (`pg_account_id`) REFERENCES `pg_account` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29  0:13:39
