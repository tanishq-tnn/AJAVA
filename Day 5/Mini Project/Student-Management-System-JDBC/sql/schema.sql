CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    course VARCHAR(50),
    marks DOUBLE
);

-- Optional sample records for testing:
INSERT INTO students (name, email, age, course, marks) VALUES
('Rahul Sharma', 'rahul@example.com', 20, 'Computer Engineering', 86.5),
('Priya Patel', 'priya@example.com', 21, 'Information Technology', 91.0),
('Amit Verma', 'amit@example.com', 22, 'Electronics', 78.5);
