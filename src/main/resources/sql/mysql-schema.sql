-- MySQL Database Schema for Tymelyne Application
-- Run this script to create the required tables

-- Create database (optional - run if database doesn't exist)
-- CREATE DATABASE IF NOT EXISTS tymelyne;
-- USE tymelyne;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(255) PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone_number VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    last_login_at BIGINT,
    member_ids TEXT,
    user_role VARCHAR(50) DEFAULT 'STUDENT',
    INDEX idx_email (email),
    INDEX idx_phone (phone_number),
    INDEX idx_active (is_active),
    INDEX idx_role (user_role)
);

-- Schools table
CREATE TABLE IF NOT EXISTS schools (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    street VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code VARCHAR(20),
    references TEXT,
    established_year INT,
    affiliated BOOLEAN DEFAULT FALSE,
    affiliation_details TEXT,
    admin_id VARCHAR(255),
    school_type VARCHAR(50),
    principal_id VARCHAR(255),
    classroom_ids TEXT,
    school_member_ids TEXT,
    creator_id VARCHAR(255),
    INDEX idx_name (name),
    INDEX idx_city (city),
    INDEX idx_state (state),
    INDEX idx_school_type (school_type),
    INDEX idx_principal (principal_id),
    INDEX idx_creator (creator_id),
    INDEX idx_affiliated (affiliated)
);

-- Classrooms table
CREATE TABLE IF NOT EXISTS classrooms (
    id VARCHAR(255) PRIMARY KEY,
    grade VARCHAR(50) NOT NULL,
    section VARCHAR(50) NOT NULL,
    school_id VARCHAR(255) NOT NULL,
    classroom_member_ids TEXT,
    students_count BIGINT DEFAULT 0,
    creator_id VARCHAR(255),
    INDEX idx_school_id (school_id),
    INDEX idx_grade (grade),
    INDEX idx_creator (creator_id),
    INDEX idx_school_grade_section (school_id, grade, section),
    FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE
);

-- School Members table
CREATE TABLE IF NOT EXISTS school_members (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    joined_date BIGINT NOT NULL,
    inactive BOOLEAN DEFAULT FALSE,
    school_id VARCHAR(255) NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_school_id (school_id),
    INDEX idx_role (role),
    INDEX idx_inactive (inactive),
    INDEX idx_user_school (user_id, school_id),
    UNIQUE KEY unique_user_school (user_id, school_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE
);

-- Classroom Members table
CREATE TABLE IF NOT EXISTS classroom_members (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    joined_date BIGINT NOT NULL,
    inactive BOOLEAN DEFAULT FALSE,
    classroom_id VARCHAR(255) NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_classroom_id (classroom_id),
    INDEX idx_role (role),
    INDEX idx_inactive (inactive),
    INDEX idx_user_classroom (user_id, classroom_id),
    UNIQUE KEY unique_user_classroom (user_id, classroom_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (classroom_id) REFERENCES classrooms(id) ON DELETE CASCADE
);

-- Insert sample data (optional)
-- INSERT INTO users (id, email, first_name, last_name, phone_number, is_active, created_at, updated_at, user_role) 
-- VALUES 
-- ('user1', 'admin@tymelyne.com', 'Admin', 'User', '+1234567890', TRUE, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'PRINCIPAL'),
-- ('user2', 'teacher@tymelyne.com', 'Teacher', 'User', '+1234567891', TRUE, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'TEACHER'),
-- ('user3', 'student@tymelyne.com', 'Student', 'User', '+1234567892', TRUE, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'STUDENT');
