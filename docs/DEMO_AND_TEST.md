# AquaSense logic correction — demonstration guide

## Recommended flow (Mimie + group)

Use a newly registered household account, e.g. name Demo Logic, unique email, state Melaka, 4 people. Leave the optional baseline blank initially. This keeps other members' existing readings intact. Use the dates below on or after 1 January 2027, while demonstrating January 2027. If demonstrating in another month, adapt the dates and calculate using that month's day count.

| Step | Action | Expected output |
|---|---|---|
| 1 | Register, then log in | No usage/bill yet (N/A). |
| 2 | Add 30 Nov 2026, 1000.00 m³ | First reading: no measurable consumption. |
| 3 | Add 31 Dec 2026, 1025.00 m³ | December usage 25 m³. December full estimated bill RM27.25 using supplied Melaka schedule. |
| 4 | Add 1 Jan 2027, 1027.00 m³ | January recorded usage 2 m³ in 1 day. Projected 62 m³; 148% above December. Estimated monthly bill RM105.17; high usage alert. Short projection is uncertain. |
| 5 | Reopen dashboard repeatedly | Same alert snapshot, no duplicate row. |
| 6 | Update 1 Jan to 1026.00 m³, reason “Mistyped meter value; actual reading is 1026” | January 1 m³; projected 31 m³; +24%; estimated monthly bill RM37.39. High usage warning clears. Old alert remains in history marked RESOLVED. |
| 7 | Test duplicates, nonnumeric, negative, future date, or 1 Jan below 1025 | Each invalid input is rejected. |
| 8 | Delete 1 Jan reading, reason “Reading belongs to another meter” | Row is hidden from active meter readings, January returns to N/A, audit table preserves the old reading and reason. |
| 9 | Add correct 1 Jan reading 1026.00 again | January estimate returns; the deleted row stays in DB; new row has new ID. |
| 10 | Open Usage Chart & PDF Report | January estimate and previous month comparison match dashboard; chart shows measured/allocated values on calendar months, report distinguishes projected from recorded. |
| 11 | Log out and log in as another household | Other household cannot see the first household's readings. |

The supplied Melaka tariff: 0–20 m³ RM0.94, 20–35 m³ RM1.69, above 35 m³ RM2.26, minimum RM9.40 per full month. These values came from the project, not independent rate verification. Only an applicable published schedule is used.

### Why update or delete?
Update is for a correction supported by the real meter, not to change consumption arbitrarily. For example, 1027 was typed but the meter photograph showed 1026. Deletion is for records that should never have been included, e.g. an entry from a different meter; not a way to reduce an actual bill. Soft delete leaves the original database row with `is_deleted=1`. Corrections and deletions are recorded with reason, original date/value/note, new values (if applicable), and timestamp.

### SQL proof for Dr
Open phpMyAdmin → aquasense_demo → SQL tab (when using --demo). Replace the example email with your chosen demo account's actual email. These queries are read-only.

```sql
SELECT m.reading_id, m.reading_date, m.reading_value, m.is_deleted
FROM meter_readings m JOIN users u ON u.user_id=m.user_id
WHERE u.email='ali.demo@aquasense.test'
ORDER BY m.reading_date, m.reading_id;

SELECT a.reading_id, a.action, a.old_date, a.old_value,
       a.new_date, a.new_value, a.reason, a.changed_at
FROM reading_audit a JOIN users u ON u.user_id=a.user_id
WHERE u.email='ali.demo@aquasense.test'
ORDER BY a.audit_id;

SELECT a.alert_id, a.usage_month, a.projected_usage, a.last_month_usage,
       a.status, a.source_key
FROM alerts a JOIN users u ON u.user_id=a.user_id
WHERE u.email='ali.demo@aquasense.test'
ORDER BY a.alert_id;
```

### Admin demonstration
1. A household in a state without a published tariff sees usage but bill N/A (no Melaka fallback).
2. In admin Tariff Management, add/edit that state's draft blocks. Only publish continuous ranges beginning at 0, ending unlimited with no overlap/gap.
3. Select the state, Publish tariff, enter effective YYYY-MM and state-specific minimum charge. Use a verified tariff in a real deployment; demo rates can be clearly labelled as fictional. If an active schedule already exists, publish a later revision beginning the next month or later. Existing historical rates are not modified.
4. Reopen a household dashboard for that state. The tariff applies only from its effective month. Deactivation preserves user data and prevents subsequent login/reading changes. Admin users cannot be deactivated.

## Suggested slide content
- Problem: cumulative readings, incomplete data, incorrect comparison, tariff fallback, and unaudited corrections.
- Solution: validated readings → monthly consumption → state tariff + min charge → projection → high usage alert → report.
- Example: 1027 corrected to 1026; projected 62 → 31 m³; warning clears; history preserved.
- Validation: no missing values treated as zero; duplicate/negative/future/non-numeric blocked; dated baseline; full vs partial period.
- Proof: screenshot of Meter Readings before/after, Dashboard comparison, audit table and soft-delete flag, PDF.
- Limitations: end-of-day observations; cross-month average is estimated; projection not utility bill; no physical meter replacement/relocation workflow.

## Test status
The complete Java source was compiled with Java 21 compiler using Java 8 source/target and the project's JFreeChart/OpenPDF dependencies. JUnit tests cover bill and tier boundaries, projection, 30% alert, smart insights, monthly intervals, missing vs zero, baseline month, tariff gaps, chart generation, PDF generation and password hashing. See latest test results below.

Manual integration checks still required on the group's XAMPP/MySQL and Eclipse: startup schema upgrade, correct login, register/profile, all reading CRUD with audit, alert history transitions, tariff publish/effective dates, admin status, actual GUI layout, database backup/restore and Git review. The actual database and GUI session were not available to the editor. Existing screenshots are historical.

**Final automated results:** 34 tests passed, 0 failed. See TEST_RESULTS.txt.

Use AESHA_GITHUB_INSTRUCTIONS.md for the pre-seeded Ali/Ramu/Chong demo mode and safe GitHub integration. The example in the table above is for a newly registered account, not the seeded Ali account.
