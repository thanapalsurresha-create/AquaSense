-- Demo data for the final presentation (Mon 4 Jan 2027).
-- Run once in phpMyAdmin (SQL tab). It removes the "test" reading and adds
-- end-of-December and early-January readings for the demo household (user_id 2).
USE aquasense;
UPDATE meter_readings SET is_deleted = 1 WHERE user_id = 2 AND note = 'test';
INSERT INTO meter_readings (user_id, reading_date, reading_value, note) VALUES
(2, '2026-12-31', 1297.00, 'End of month reading'),
(2, '2027-01-04', 1303.00, 'Weekly check');
