-- Create database for Urban Planning in Greece application
CREATE DATABASE IF NOT EXISTS urbanplanningingreecedb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Grant privileges to user8
GRANT ALL PRIVILEGES ON urbanplanningingreecedb.* TO 'user8'@'%';
FLUSH PRIVILEGES;

-- Use the database
USE urbanplanningingreecedb;

-- Create stored_files table for file uploads
CREATE TABLE IF NOT EXISTS `stored_files` (
    `file_id` BIGINT NOT NULL AUTO_INCREMENT,
    `original_filename` VARCHAR(255) NOT NULL,
    `content_type` VARCHAR(100) NOT NULL,
    `file_size` BIGINT NOT NULL,
    `file_data` MEDIUMBLOB NOT NULL,
    `uploaded_at` DATETIME NOT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` DATETIME NOT NULL,
    `updated_at` DATETIME,
    PRIMARY KEY (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

