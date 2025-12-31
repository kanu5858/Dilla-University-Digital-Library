-- Create default admin user for Dilla University Digital Library
-- Email: Admin@du.edu.et
-- Password: Admin@123
-- Role: Administrator

-- This script creates the admin user with BCrypt hashed password
-- Run this manually if you need to recreate the admin user

INSERT INTO app_user (email, password_hash, is_admin) 
VALUES (
    'Admin@du.edu.et', 
    '$2a$10$rOzJqQjQjQjQjQjQjQjQjOzJqQjQjQjQjQjQjQjQjQjQjQjQjQjQjQjQ', 
    true
) ON CONFLICT (email) DO NOTHING;

-- Verify admin user creation
SELECT id, email, is_admin, created_at 
FROM app_user 
WHERE email = 'Admin@du.edu.et';

-- Note: The password hash above is a placeholder. 
-- The actual hash will be generated automatically by the application
-- using BCrypt.hashpw("Admin@123", BCrypt.gensalt())
