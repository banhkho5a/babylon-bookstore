-- Run once per machine as the MySQL root user:
--   mysql -u root -p < db/setup_database.sql
-- Creates the database and the login the app uses (matches db.properties.example).

CREATE DATABASE IF NOT EXISTS babylon
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'babylon_app'@'localhost' IDENTIFIED BY 'babylon_dev_pw';
GRANT ALL PRIVILEGES ON babylon.* TO 'babylon_app'@'localhost';
FLUSH PRIVILEGES;
