# Roadmap
Nothing from the README, `docs/`, the binding build prompt or the 25 December recovery packet is dropped. "Built" means built in the HTML app and tested in a browser at phone size. It does not mean tested on a real phone. Tests are in `tests/companion.test.mjs`.

## Milestone 1
| Item | Status | Test or blocker |
|---|---|---|
| Vault: PIN, encrypted records, auto-lock, rate limit, change PIN | Built | nothing readable on disk; wrong PIN; tampered record; leaving locks it |
| Encrypted manual backup and restore | Built | backup moves to a new phone |
| Older craving-tracker backups come across | Built | backups from the older craving tracker |
| 1 Pain-Pattern Journal, 2 Tracking Page (one shared record) | Built | every page; every printed field |
| 3 Flare Reconstruction, with the 48 hours before | Built | the helpers |
| 4 Truth Gate, in every page, moves and review list | Built | Truth Gate |
| 5 Pre-Appointment, counts from the record | Built | the helpers |
| 6 Treatment log with search, 7 Side effects with "not reported yet" | Built | the helpers |
| 8 Functional Cost, date-range report | Built | the helpers |
| 9 Pacing Log, side by side, later fields stay open | Built | every page |
| 10 ER Prep Sheet, field-by-field show without PIN | Built | without the PIN |
| 11 Amputation page | Built | every page |
| 12 Intake, 13 Before Group, 14 If I Slipped, 15 My Tuesday | Built | every page; "I used" changes nothing earlier |
| 13: merge with the original Group-Prep tool | HOLD | Original ZIP (group-prep.html, widget.js, widget.json, README.txt) not found |
| 16 Craving Tracker and patterns | Built | the helpers; locked phone |
| 17 Red-Flag Door, numbers | Built | locked, offline, all numbers |
| 17 Red-Flag Door, overdose and Chapter Nineteen text | HOLD | Author has to supply or approve the book's text |
| 18 Overlap Log, "this one pulled that one" | Built | the helpers |
| All README passports, custom ones, several at once | Built | backup test; every page |
| One timeline, selective export and print, exact preview | Built | every page (file is compared with the preview) |
| Android shell, phone key, file, print, dialer, back button | Built | `tests/emulator.mjs` on pretend phones, Android 14 and 16. Not on a real phone |
| APK from GitHub Actions | Built | Every push. Test app only, until the permanent key exists |
| Permanent signing key | HOLD | Rob makes it: `docs/SIGNING_KEY.md`. The signing itself is rehearsed in every build with a throwaway key |

## Recovery packet
| Item | Status | What is left |
|---|---|---|
| PC-H01 Legacy Journal sizes and optional fields | Built, partly | Import and export of Legacy Journal JSON; the 15 skeletons |
| PC-H02 Six finer truth labels | Built, partly | Donor JSON round trip |
| PC-H03 Communication mode ("Show someone") | Built, partly | Painted pain map joins it in Milestone 2 |
| PC-H04 Care owed and contradiction history | Built, partly | Document hash links need document storage (Milestone 2) |
| PC-H05 Amputation care records | Built, partly | Dated photographs (Milestone 2) |
| PC-H06 What it cost, what it moved | Built | |
| PC-H07 Import of chosen notes from the past | Milestone 2 and 4 | Whole feature. "Written later" marking exists now |
| PC-H08 Setbacks and comebacks | Built, partly | Attachments (Milestone 2) |
| PC-H09 Group-Prep donor | HOLD | The original ZIP |
| PC-H10 Resource directory, printable pocket passport, QR | Milestone 4 | Page links work now: `index.html#crave`, `#door`, `#group` |
| PC-H11 Photos, voice, annotations, dedup by hash | Milestone 2 | Whole feature |
| PC-H12 Reminders, refills, transport | Milestone 3 | Whole feature, needs the Android app |

## Milestone 2
Tactile pain canvas (`PAIN_CANVAS.md`), photos and voice (`DIARY_MULTIMEDIA.md`), medical document storage and search, diary episode durations, day/week/month views and documented pain-free days (`DAILY_PAIN_DIARY.md`).

## Milestone 3
Reminders and calendar (`MEDICAL_REMINDERS.md`), home-screen widgets with neutral wording, medication cabinet, gentle pacing reminder.

## Milestone 4
Book QR links into each page, caregiver instructions beyond the copy page, desktop packaging, resource directory, legacy import, treatment outcome matrix view, personal baseline view.

## Built early
Night log, Caregiver copy, Work and accommodation record. They were listed as "later" and needed nothing new.

## Needs a decision from the author
- **`recovery.html` has a jumping-buttons bug:** its messages push the page down and let it jump back up nine seconds later. Fixed in `app/index.html`. `recovery.html` was left alone, as the handoff says. Say the word to fix it there too.
- **Full phone:** the web viewer does not promise to keep an app's storage when a phone runs completely out of space. Android gives the app no switch for that. A backup file is the protection.
- **Erase everything:** `MEDICAL_VAULT.md` asks for delete; the standing rules say history is never erased. The app archives only. Clearing the app's storage is the only full erase today.
- **Tolerance warning on page 14:** uses the sentence already in `recovery.html`. It needs the author's and a clinician's approval.
