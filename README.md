# AquaSense – Smart Water Usage & Bill Predictor System

BITP 3113 Object-Oriented Programming · Group K · UTeM

AquaSense is a Java desktop app that helps a household track its water meter readings, see its bill predicted before the month ends, and get an alert when usage is going up. An admin manages the users and the water tariff rates.

**Team:** Surresha A/P Thanapal (Leader), Meen, Mimi, Piya, Wen, Aida

## Main features

**Household user**
- Register and log in, with clear error messages
- Add meter readings by typing the date (2026-12-30 or 20261230) or picking it from a calendar
- Readings are checked before they are saved: empty, future, duplicate, or lower than the last reading are all blocked
- Dashboard: usage so far, bill so far, projected month-end bill, and a step-by-step bill calculation
- Smart insights: litres per person per day, monthly target, leak check, reading reminder, Windows pop-up notifications
- Alert when the projected usage is more than 30% above last month, with an Alert History page
- Usage charts and a monthly PDF report

**Admin**
- Search, activate and deactivate users
- Set the tiered water tariff for each state

## Built with

Java 8 · Swing · FlatLaf · MySQL (XAMPP) · JDBC · JFreeChart · OpenPDF · JUnit 5 · Maven

The code follows MVC: `model`, `view`, `controller`, plus `dao` for the database and `util` for the calculations.

## How to run

1. **Start the database.** Open XAMPP and start **Apache** and **MySQL**.
2. **Create the database.** Go to http://localhost/phpmyadmin, open the **Import** tab, and import `database/aquasense.sql`. This creates the `aquasense` database with 4 tables, the tariff rates and two test accounts.
3. **Open the project.** In Eclipse: File → Import → Maven → Existing Maven Projects, then choose this folder.
4. **Download the libraries.** Right-click the project → Maven → Update Project. This needs internet.
5. **Run.** Open `src/main/java/com/aquasense/main/Main.java` and click Run.

The database connection is in `dao/DBConnection.java`: `localhost:3306`, user `root`, empty password (the XAMPP default).

## Demo mode (for the final presentation)
In Eclipse, open Run Configurations for `Main.java`, and under Program arguments type `--demo`. The app then uses a separate `aquasense_demo` database with 3 fictional households (Ali, Ramu, Chong) and a demo admin. Your normal `aquasense` database is not touched. The window title shows **[DEMO DATABASE]**.

| Role | Email | Password |
|---|---|---|
| Admin | admin.demo@aquasense.test | Demo123! |
| Ali | ali.demo@aquasense.test | Demo123! |
| Ramu | ramu.demo@aquasense.test | Demo123! |
| Chong | chong.demo@aquasense.test | Demo123! |

The demo script and the lecturer's feedback checklist are in `docs/AESHA_GITHUB_INSTRUCTIONS.md`, `docs/DEMO_AND_TEST.md` and `docs/DR_RECORDING_FEEDBACK.md`.

## Test accounts

| Role | Email | Password |
|---|---|---|
| Household | user@aquasense.com | user123 |
| Admin | admin@aquasense.com | admin123 |

## Optional SQL files

- `database/update_tariff_2025.sql` updates an older database to the current Melaka rates (RM0.94 / RM1.69 / RM2.26 per m³, minimum charge RM9.40).
- `database/demo_readings_jan2027.sql` adds demo readings for the household account. Run it on or after 4 January 2027.

## Tests

Run `src/test/java` as JUnit tests. There are 36 tests, covering the tier prices, the minimum charge, the projection, the 30% alert, the leak check, the reminder, the monthly usage split, date and meter input checks, and password hashing.

## Screenshots

![Dashboard](docs/screenshots/dashboard.png)
![Usage charts](docs/screenshots/charts.png)
![Alert History](docs/screenshots/alerts.png)
