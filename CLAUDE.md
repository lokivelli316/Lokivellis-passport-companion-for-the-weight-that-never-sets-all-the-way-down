# Read this first
The owner's rules for every session in this repo, in his words. Then read `docs/HANDOFF.md`, `docs/WORKING_PAGES.md` and `docs/ROADMAP.md`.

# STANDING RULES
- One touch must be enough on the worst day. No required questionnaire.
- History is never reset or silently erased. Accomplishments are never deleted. Corrections
keep the original. "Remove" archives it.
- A missed day is a missed day. No streaks, shame, scores or punishment. Opening this app
should never feel like walking into a courtroom.
- No diagnosis, treatment advice or dose suggestions.
- All records are encrypted and stay on the phone. No account, ads, tracking or cloud. The APK
does not request INTERNET permission.
- Notifications use neutral wording.
- Text defaults to 20px, adjustable 16 to 36+. Touch targets at least 48px. Several themes.
Eye modes including migraine comfort. Motion on/off/pause/speed. No strobing. Settings are
saved. Every control works.
- No pink, magenta or purple in the interface.
- Leave the original index.html untouched. Build the new app beside it.
- This repo is public. Never commit medical data, the manuscript, passwords or signing keys.
Tests use made-up data.
- Explain things to me in plain language. I work from my phone.

# BUILD AND DELIVERY
- GitHub Actions builds the APK so I can download it to my phone.
- Sign every version with the same permanent key so updates install over the old one without
wiping records. Keep the key in GitHub Secrets. Walk me through creating it and backing it up.
- Work on a new branch and open a pull request. Do not merge it.

# VERIFY BEFORE CLAIMING DONE
- Automated tests: every module saves, reopens, corrects, exports and survives a restart.
One-tap save with all details blank. Module 14 and "I used" change no earlier record. Red-Flag
Door opens while locked and offline.
- Automated tests: wrong PIN, tampered data, auto-lock, backup and restore, no plaintext on
disk.
- Compare the built app against every field in docs/WORKING_PAGES.md and list any mismatch.
- Run the V1 raidspray skill from lokivelli316/Lokivellian-skills at commit
ab1cd7ef1a5ba47025d360bc62ff96b7ac7051ad. If you cannot reach it, report HOLD and say why.
- Finish with three lists: **DONE** with proof, **HOLD** with the exact blocker, **NEEDS ROB'S
PHONE** with simple steps to test.
