-- =============================================
-- Database & Table Setup for Student CRUD App
-- Run this script in PostgreSQL before starting the application
-- =============================================

-- Step 1: Create the database (run as superuser)
-- CREATE DATABASE student_db;

-- Step 2: Connect to the database and run the rest
-- \c student_db

-- Step 3: Create the students table
CREATE TABLE IF NOT EXISTS students (
    id      SERIAL PRIMARY KEY,
    name    VARCHAR(100)  NOT NULL,
    email   VARCHAR(150)  NOT NULL UNIQUE,
    course  VARCHAR(100)  NOT NULL
);

-- Step 4: (Optional) Insert sample data for testing
INSERT INTO students (name, email, course) VALUES
    ('Alice Johnson',  'alice@example.com',  'Computer Science'),
    ('Bob Smith',      'bob@example.com',    'Mathematics'),
    ('Carol White',    'carol@example.com',  'Data Science');
