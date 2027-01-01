# AquaSense — Pre-demo feedback and action checklist
Source: 20261229_092324.m4a (21:10). Entire recording processed with Faster-Whisper multilingual. This is a context-based summary, not verbatim quotations or independently verified speaker attribution. Some portions remain unclear.

## Dr's feedback, by recording time
| Time | Feedback / question | Action for the group |
|---|---|---|
| 00:00–02:43 | Explain how water readings are calculated. Show actual month names/dates. Think of a first-time household user; justify dates, periods and decisions. Every presenter should understand the logic. | Label the current and previous periods, give data sources and a dated scenario. |
| 03:10–05:20 | Explain warning signs and how they relate to objectives; who sets tariffs, how usage is obtained, and how the current tariff appears. Demonstrate in a chronological flow, not by jumping between screens. | Admin sets applicable tariff; household records actual meter readings; system derives consumption, prediction and warning. Show formula and applicable tariff. |
| 05:20–06:40 | Why add or update a reading? A practical case is a wrongly entered meter value. | Demonstrate a measured reading, wrong value, correction and recalculated usage/bill. |
| 06:40–08:00 | Control date formats or give clear input guidance. Prevent inappropriate inputs such as ABC. Users should know which input format is accepted. | Validate input and search; show examples, including an invalid date and text. |
| 08:00–10:00 | Explain why search is needed when users accumulate many months of records. Show changes using database tables. Explain soft delete. | Search a selected older date, show before/after SQL, demonstrate soft delete rather than deletion of the row. |
| 10:30–12:33 | Features should meet project objectives and be useful, clear and smooth; avoid complexity merely to add features. Keep presentation about 20 minutes; coordinate slide presenter and system demonstrator. | Prioritize an end-to-end scenario, concise slides and timed rehearsal. |
| 13:06–15:59 | Explain the usage chart, percentages and comparison period. Why only three months? Can users look further back? Consider their needs and ask actual household users; otherwise justify the project scope. | Offer meaningful date-range/month choices, show historical examples, obtain genuine user feedback rather than inventing it. |
| 16:52–18:45 | Alert History: make it understandable; explain who makes the projection, when and based on what. Household is the projection user; admin manages the system. Consider target scope (Melaka versus Malaysia). | Show where household enters meter values, and how the system derives a projection and alert; show formula and explain missing data. Define geographic and tariff scope. |
| 18:45–19:18 | Demonstrate several household accounts, e.g. Ali, Ramu and Chong, to make the flow and comparisons understandable. | Create separate fictional demo accounts, each with its own meter records. Demonstrate login and separate results. |
| 19:32–21:01 | Revisit last-month labels and why not allow other older months; let user select meaningful periods, subject to design choices. | Show selected historical month; verify consistent results in dashboard, chart and report. |

## Compare with AquaSense_Corrected
This is a source-code comparison, not confirmation of live GUI/database behavior.
- [ ] Dashboard actual calendar-month labels and month selector; verify visually.
- [ ] Usage = difference between measured cumulative readings. First reading alone is N/A. Verify two readings in same month and across month boundary.
- [ ] Projection derived from measured coverage, not typed arbitrarily. Bill Calculation / How to Use provide explanation; demonstrate before and after a newly entered reading.
- [ ] Tariff by state and effective month. Original Melaka schedule provided; other states require an explicit valid schedule. Confirm geographic scope with team; do not represent all states as verified.
- [ ] Add/update/delete validation; reason for corrections and soft-delete audit. Verify database migration, reading_audit, original record is_deleted flag.
- [ ] Date input examples; date parser accepts several formats. Search rejects alphabetic input, but currently permits numeric partial strings; consider enforcing a valid full date or YYYY-MM range, and test impossible dates.
- [ ] Chart period selector (3, 6, 12 months) and historical calendar months. Demonstrate more than three months if readings exist; explain the available time range. Do not fabricate real user interviews.
- [ ] High usage warning threshold currently 30% above previous comparable full month; justify the threshold as a project decision, not a proven universal threshold. Corrected alert records track a calculated snapshot and status.
- [ ] Separate household data by user ID. Prepare three fresh fictional household accounts (Ali, Ramu, Chong) and test that each sees their own readings and projections only.
- [ ] Admin manages users and tariff drafts/published schedules; household reads, corrects, and views predictions/reports. Verify the live flow.
- [ ] Team agrees on actual dates and scenarios; backup database before testing and review on a separate branch before merging.
- [ ] Rehearse presentation with slide speaker + system operator. Keep within the time guidance from Dr (about 20 minutes); cover the objectives, not every button.

## Suggested demonstration sequence
1. Explain the project objective and household vs admin roles.
2. Admin shows one published tariff schedule and effective month.
3. Register or log in to a household account. A new account with no readings displays N/A.
4. Add two actual meter readings with their dates; calculate consumption and show the calculation source.
5. Show monthly usage, projection, estimated bill and selected comparison month.
6. Demonstrate an incorrect reading, correction reason, and recalculated result. Search a historical date and show validation.
7. Soft-delete a mistaken record; prove it still exists with is_deleted=1; show audit history and updated dashboard/alert, if relevant.
8. Show chart (multiple periods), alert history and report. Sign in as another fictional household to verify isolation.
9. End with objective achievement and limitations.

Unclear passages (especially 03:29–04:02, around 10:00–10:25 and 17:22–17:38) should be checked against the original recording if exact wording is important. No further project code changes were made during the recording review.

## Revised implementation status
Source changes for the checklist were implemented in this final revision: strict date/month search, explicit projection and tariff calculation, published rate preview, historical end-month and range controls, independent demo accounts, audit evidence and updated alert context. Automated tests pass; the live MySQL/Eclipse checklist in AESHA_GITHUB_INSTRUCTIONS.md is still required. Scope and actual household research remain team decisions.
