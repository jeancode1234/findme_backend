-- ============================================
-- FindMe GeoLink Africa - Database Schema
-- Complete Structure with Relations
-- ============================================

-- Database Creation
CREATE DATABASE IF NOT EXISTS findme;
USE findme;

-- ============================================
-- TABLE: users
-- ============================================
CREATE TABLE users (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    status VARCHAR(50) NOT NULL DEFAULT 'active',
    country VARCHAR(10),
    city VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL
);

-- Indexes for users
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_city ON users(city);

-- ============================================
-- TABLE: addresses
-- Relations: user_id → users.id (CASCADE DELETE)
-- ============================================
CREATE TABLE addresses (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    label VARCHAR(255),
    country VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    street VARCHAR(255) NOT NULL,
    house_number VARCHAR(50) NOT NULL,
    postal_code VARCHAR(20),
    gps_latitude DECIMAL(10, 8) NOT NULL,
    gps_longitude DECIMAL(11, 8) NOT NULL,
    photo VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for addresses
CREATE INDEX idx_addresses_user_id ON addresses(user_id);
CREATE INDEX idx_addresses_city ON addresses(city);
CREATE INDEX idx_addresses_district ON addresses(district);
CREATE INDEX idx_addresses_status ON addresses(status);

-- ============================================
-- TABLE: draft_addresses
-- Relations: user_id → users.id (CASCADE DELETE)
-- Purpose: Save incomplete address forms
-- ============================================
CREATE TABLE draft_addresses (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    label VARCHAR(255),
    country VARCHAR(100),
    city VARCHAR(100),
    district VARCHAR(100),
    street VARCHAR(255),
    house_number VARCHAR(50),
    postal_code VARCHAR(20),
    gps_latitude DECIMAL(10, 8),
    gps_longitude DECIMAL(11, 8),
    photo VARCHAR(500),
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_draft_address_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for draft_addresses
CREATE INDEX idx_draft_addresses_user_id ON draft_addresses(user_id);
CREATE INDEX idx_draft_addresses_saved_at ON draft_addresses(saved_at);

-- ============================================
-- TABLE: support_messages
-- Relations: None (standalone)
-- Purpose: Customer support requests
-- ============================================
CREATE TABLE support_messages (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'pending',
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for support_messages
CREATE INDEX idx_support_messages_status ON support_messages(status);
CREATE INDEX idx_support_messages_created_at ON support_messages(created_at);

-- ============================================
-- TABLE: password_reset_tokens
-- Relations: user_id → users.id (CASCADE DELETE)
-- Purpose: Password reset functionality
-- ============================================
CREATE TABLE password_reset_tokens (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    used_at TIMESTAMP NULL,
    CONSTRAINT fk_reset_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indexes for password_reset_tokens
CREATE INDEX idx_password_reset_tokens_token ON password_reset_tokens(token);
CREATE INDEX idx_password_reset_tokens_user_id ON password_reset_tokens(user_id);
CREATE INDEX idx_password_reset_tokens_expires_at ON password_reset_tokens(expires_at);

-- ============================================
-- ENTITY RELATIONSHIP DIAGRAM
-- ============================================
-- 
-- users (1) ----< (N) addresses
--   |              |
--   |              +-- user_id FK → users.id (CASCADE)
--   |
--   +----< (N) draft_addresses
--          |
--          +-- user_id FK → users.id (CASCADE)
--   |
--   +----< (N) password_reset_tokens
--          |
--          +-- user_id FK → users.id (CASCADE)
--
-- support_messages (standalone table)
--
-- ============================================
-- RELATIONSHIP DETAILS
-- ============================================
-- 
-- 1. users → addresses (One-to-Many)
--    - One user can have multiple addresses
--    - When a user is deleted, all their addresses are deleted (CASCADE)
--
-- 2. users → draft_addresses (One-to-Many)
--    - One user can have multiple draft addresses
--    - When a user is deleted, all their drafts are deleted (CASCADE)
--
-- 3. users → password_reset_tokens (One-to-Many)
--    - One user can have multiple reset tokens
--    - When a user is deleted, all their tokens are deleted (CASCADE)
--
-- 4. support_messages (No relations)
--    - Independent table for support requests
--
-- ============================================
-- TABLE SUMMARY
-- ============================================
-- Total Tables: 5
-- Foreign Keys: 3 (all CASCADE DELETE)
-- Indexes: 13
-- 
-- Tables:
-- - users (central entity)
-- - addresses (user addresses)
-- - draft_addresses (user draft addresses)
-- - support_messages (customer support)
-- - password_reset_tokens (authentication)
--
