-- Run this once in phpMyAdmin (SQL tab) to update an existing AquaSense database
-- to the latest Melaka domestic tariff (SAMB, from 1 Aug 2025).
USE aquasense;
UPDATE tariff_rates SET rate_per_m3 = 0.94 WHERE state = 'Melaka' AND min_usage = 0;
UPDATE tariff_rates SET rate_per_m3 = 1.69 WHERE state = 'Melaka' AND min_usage = 20;
UPDATE tariff_rates SET rate_per_m3 = 2.26 WHERE state = 'Melaka' AND min_usage = 35;
