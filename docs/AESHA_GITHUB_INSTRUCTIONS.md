# AquaSense — implementation handover to Aesha
## Priority: Dr's pre-demo feedback first, then related logic fixes
This ZIP contains the revised group source code (Java/Maven/Swing/MySQL), not a separate GitHub repository. It is based on the supplied AquaSense_Latest snapshot, not a live pull of the current shared main. Do not delete teammates' files, replace the .git directory, overwrite newer work, or reset the database.

## 1. Review and integrate on the existing group GitHub repository
1. In GitHub Desktop select the group's AquaSense repository, switch to main, Fetch origin and Pull origin. Make sure your own local changes are committed/stashed safely.
2. Back up the local project and export the entire existing MySQL aquasense database using phpMyAdmin. Never run a reset or import the initial seed SQL over existing tables.
3. Create a new branch from up-to-date main: fix/dr-feedback-logic.
4. Extract the ZIP outside the existing clone. Compare the extracted project with the latest repository; merge the corrected src/main/java files, src/test/java tests, pom.xml, README.md, database/ and docs/ changes into the existing clone. If the group has newer work since AquaSense_Latest, preserve those additions and integrate the logic manually. Do not replace .git, .project, .classpath or .settings. Do not commit target/, DB backups, or private credentials.
5. In Eclipse, open the project from the existing GitHub clone (or import Existing Maven Projects), right-click > Refresh, Maven > Update Project, then Project > Clean. Confirm no red build errors. Run the tests (mvn test or Eclipse Run As > JUnit Test).
6. Run the safe demo mode below. Test all flow and compare expected values. Check existing-database migration only on a backed-up disposable copy first. Fix any integration conflicts before committing.
7. In GitHub Desktop review every changed file and the diff. Commit with message "Fix AquaSense business logic and pre-demo feedback". Push the new branch. Open a pull request into main and ask teammates to review + test before Merge pull request. Only merge after the tests pass on the actual group environment.
8. All other teammates Fetch origin > Pull origin on main, Refresh Eclipse and Maven > Update Project. Rehearse the end-to-end demo using the same revision.

## 2. Start a safe, separate demonstration database
- Start XAMPP MySQL (and Apache for phpMyAdmin).
- Run Configurations > Java Application > Main > Arguments > Program arguments: --demo > Apply > Run.
- The app creates aquasense_demo locally, if needed; it does not connect to the ordinary aquasense database in this mode. The seed runs once; subsequent runs preserve the demo edits. The database user needs CREATE/ALTER privileges. Check the window title says [DEMO DATABASE].
- The new demo DB uses the original project-provided Melaka tariff schedule. No live account is required.
- For ordinary use remove --demo from Program arguments. Normal startup upgrades existing schema in place, so back up beforehand.

All fictional login credentials (demo DB only):
| Role | Email | Password |
|---|---|---|
| Admin | admin.demo@aquasense.test | Demo123! |
| Ali | ali.demo@aquasense.test | Demo123! |
| Ramu | ramu.demo@aquasense.test | Demo123! |
| Chong | chong.demo@aquasense.test | Demo123! |

## 3. Present in a coherent scenario (about 20 minutes)
1. Explain problem, objective, scope (household water usage prediction in Melaka; other states require their own published rates).
2. Admin signs in, selects Melaka in tariff management, clicks View published, and shows current effective schedule, rates and minimum. Draft edits alone do not change household calculations. Log out.
3. Register a new household with no baseline. Show N/A, add first reading and show N/A again. Explain why a first cumulative value is not consumption.
4. Sign in as Ali. The demo contains six completed months, last month 25 m³ and last cumulative reading 1125.00. The current month initially has no readings. Let d = today's day of month, N = total days in the current month. Enter today's date and a simulated reading 1125 + 2d. For example, 1 January 2027: 1127.00. Show recorded use 2d and projected use 2N. Use Bill Calculation to show actual dates, formula, comparison and published tariff. For January, expected 62 m³, estimated RM105.17, +148% above December, high-usage alert.
5. Explain the simulated meter photo actually says 1125 + d, so the original entry was wrong. Select today's row, update to 1125 + d (e.g. 1126 on 1 January), enter a correction reason. The January projection becomes 31 m³, estimated bill RM37.39, +24%; previous alert no longer active. Do not claim use actually changed; the recorded estimate was corrected. Use SQL proof below.
6. Search a previous month (e.g. December 2026 via 2026-12), valid exact date, and invalid searches ABC or 2026-02-30. Try duplicate date, future date, lower cumulative value and letters for meter input. Reject all invalid cases.
7. Soft-delete the current row with reason "Simulated reading belongs to another meter". Show proof is_deleted=1 and audit record; current usage returns N/A. Add the correct observation again to restore estimation.
8. Show Usage Charts: choose an older End month and 3/6/12/24-month ranges; missing months blank, * indicates incomplete or allocated recorded usage. Summary cards compare full/projection with previous month. Open monthly report, select historical period, export PDF. Explain chart recorded/allocated usage vs projection.
9. Log in separately as Ramu and Chong. Compare only each household's own usage against its own previous month. They have independent records, not readings mixed with Ali. Ramu uses 0.5 m³/day; Chong uses 1 m³/day in initial demo seed. These are explicitly fictional demo data, not actual user research.
10. Conclude objectives and limitations: estimates, not official utility bills; 30% is a project threshold, not a verified universal standard. Real user feedback should be collected and cited only if actually obtained.

The demo seed is based on the date of first launch. If you rehearse in a later month, check the last actual reading dates in the table before using the above numbers. For a new month, use an appropriate test account and recalculate from that account's most recent month-end reading. Do not delete a database to repeat the demonstration.

## 4. Read-only database evidence
In phpMyAdmin select aquasense_demo > SQL tab. Execute the queries in DEMO_AND_TEST.md for the email ali.demo@aquasense.test. Show the reading row before and after update, the preserved row after deletion, and reading_audit old/new data. Query again after correction to show alert status. Do not run DELETE or DROP.

## 5. Required acceptance checks before GitHub merge
- [ ] Fresh --demo startup and repeated startup preserve data
- [ ] Original aquasense DB unaffected by demo mode; normal migration tested on backup
- [ ] Register + login; admin vs household permissions; deactivated user login blocked
- [ ] New account N/A; first reading N/A; add/update/soft-delete with audit
- [ ] Invalid input and search cases; correct handling of older valid dates
- [ ] Ali high projection and correction; alert history correctly resolves/unassesses; no duplicate snapshot
- [ ] Ramu/Chong isolation; correct current and previous month labels; auto calculation
- [ ] Chart historical end month and period filters; report values and PDF match labelled calculations
- [ ] Published Melaka rate matches project-provided data; historical schedules unchanged; missing rate N/A
- [ ] All windows readable on demo screen; actual GUI and database integration tested
- [ ] No teammate's newer work lost; PR reviewed before merge
