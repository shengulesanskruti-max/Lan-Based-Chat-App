-- ================================================================
-- LAN Messaging System - Database Setup Script
-- Run this ONCE on the HOST (server) laptop in MySQL Workbench
-- ================================================================

-- Step 1: Fresh database (wipes everything clean)
DROP DATABASE IF EXISTS chatdb;
CREATE DATABASE chatdb;
USE chatdb;

-- Step 2: Create tables (empty, no predefined users)
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender VARCHAR(50),
    message TEXT,
    timestamp DATETIME
);

-- Step 3: Allow remote connections from any laptop on the same WiFi
-- This lets friend's laptop connect to YOUR MySQL
CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY 'Sans@12345678';
GRANT ALL PRIVILEGES ON chatdb.* TO 'root'@'%';
FLUSH PRIVILEGES;

-- Done! Users will register through the Login window.
-- No predefined users - completely general template.
