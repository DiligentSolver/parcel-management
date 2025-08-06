-- Initial setup script for the Parcel Management System
-- Run this script manually only when you need to reset the database

-- Create the officer account (password is 'Officer@123')
INSERT INTO users (customer_id, customer_name, email, mobile_number, address, password, role, preferences)
SELECT 'OFF00001', 'System Officer', 'officer@parcel.com', '+911234567890', 'Head Office', 
'$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'OFFICER', NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE customer_id = 'OFF00001');
