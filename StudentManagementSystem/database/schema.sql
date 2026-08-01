-- Student Management System - Database Schema
-- Run this in MySQL to set up the database

CREATE DATABASE IF NOT EXISTS student_management;
USE student_management;

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    course VARCHAR(100) NOT NULL,
    enrollment_date DATE DEFAULT (CURRENT_DATE),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Sample data so the app has something to show right away
INSERT INTO students (name, email, phone, course, enrollment_date) VALUES
('Aarav Sharma', 'aarav.sharma@example.com', '9876543210', 'Computer Science', '2024-06-01'),
('Priya Reddy', 'priya.reddy@example.com', '9876543211', 'Information Technology', '2024-06-02'),
('Rohan Verma', 'rohan.verma@example.com', '9876543212', 'Electronics', '2024-06-03');
