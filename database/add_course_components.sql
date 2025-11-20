-- Add course_components table for storing assessment components and their weights
USE univ_erp;

CREATE TABLE IF NOT EXISTS course_components (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL,
    component_name VARCHAR(50) NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,
    FOREIGN KEY (course_code) REFERENCES courses(code) ON DELETE CASCADE,
    UNIQUE KEY unique_component (course_code, component_name),
    INDEX idx_course (course_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Add default components for existing courses (if any)
-- This will be handled by the application when courses are created/updated

