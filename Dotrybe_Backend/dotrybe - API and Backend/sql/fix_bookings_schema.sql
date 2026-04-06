-- Fix Dotrybe Bookings Schema
-- Execute this SQL file to update the bookings table to support cancellations
-- and ensure booking_date is properly defaulted
-- 
-- IMPORTANT: Backup your database before running these queries!

-- 1. Add 'cancelled' status to the booking status enum
-- This allows bookings to be cancelled (currently only supports: pending, confirmed, completed)
ALTER TABLE bookings 
MODIFY COLUMN status ENUM('pending','confirmed','completed','cancelled') 
DEFAULT 'pending';

-- 2. Ensure booking_date has a proper default timestamp
-- This ensures that when a booking is inserted without specifying booking_date, 
-- it automatically uses the current timestamp
ALTER TABLE bookings 
MODIFY COLUMN booking_date DATETIME 
NOT NULL 
DEFAULT CURRENT_TIMESTAMP;

-- Verify the changes
DESCRIBE bookings;

-- Optional: View current bookings (should not show any changes if data exists)
SELECT * FROM bookings LIMIT 10;
