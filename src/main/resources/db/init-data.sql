-- Initial setup script for the Parcel Management System
-- Run this script manually only when you need to reset the database

-- Create the officer account (password is 'Officer@123')
INSERT INTO users (customer_id, customer_name, email, mobile_number, address, password, role, preferences)
VALUES ('OFF00001', 'System Officer', 'officer@parcel.com', '+911234567890', 'Head Office', 
'$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'OFFICER', 'System preferences');

-- Create another officer for testing (password is 'Admin@456')
INSERT INTO users (customer_id, customer_name, email, mobile_number, address, password, role, preferences)
VALUES ('OFF00002', 'Admin Officer', 'admin@parcel.com', '+919876543210', 'TCS Mumbai', 
'$2a$10$fzKCQuJ9qYJ7lJ5OfAm2le4bxXxN3N4JsIe4bwYunkEn90vb4XVwm', 'OFFICER', 'Admin preferences');
