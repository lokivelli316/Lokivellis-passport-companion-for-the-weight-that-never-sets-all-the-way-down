# Lokivelli's Passport Companion
Official digital companion to *The Weight That Never Sets All the Way Down: Field notes from the country of chronic pain*.

Patient-controlled, offline-first documentation, not diagnosis or treatment software. No mandatory account, subscription, telemetry, or medical-data sale. Never commit personal records or the unpublished manuscript. Public visibility is not a software license; licensing remains the author's decision.

## Foundation scope
All manuscript passports: migraine, recovery, back pain, joint pain/arthritis/gout, nerve pain, fatigue, autoimmune flares, diabetes, gastrointestinal, sinuses/allergies, fibromyalgia, trigeminal neuralgia, hypermobility/EDS, endometriosis/pelvic pain, sickle cell, ME/CFS/PEM, amputation, sciatica. Support multiple concurrent passports and custom entries. Shared event timeline, medication/allergy history, functional impact, group preparation, provider records, emergency passport, selective exports, printable working pages. Preserve Truth Gate provenance: observation, feeling, assumption, retrospective reconstruction; distinguish provider-issued evidence. No mandatory numeric pain scores or streaks.

## Delivery targets
Standalone HTML, installable offline PWA, Android APK and native home-screen widgets, desktop access, printable PDF and QR chapter links. Reuse existing Group-Prep and Legacy Journal implementations after inspection and privacy review; do not replace them blindly. Shared schema and accessibility controls including migraine comfort, font scaling, contrast, motion off and large touch targets.

## Claude handoff
Recover original Group-Prep ZIP and manuscript from author-provided private sources. Inventory every working page and existing module, map requirements to implementation and tests, preserve source hashes. Inspect Legacy Journal before integration. Implement encrypted local storage and explicit export consent before real medical data use. Clinician review of safety content required; no automated treatment recommendations. Verify offline install, Android widget, backup/restore, selective disclosure and accessibility on actual devices. Do not claim deployment or verification without evidence.

## Status
Initial architecture contract only; subsequent source commits are prototypes until tested. No clinical or security certification.

## Recovery log (prototype)
`recovery.html` is the first working piece with encrypted storage: one-tap cravings, uses, wins, pain, sleep, missed doses and group, plus the My Tuesday page. Spec, limits and status: [docs/CRAVING_TRACKER.md](docs/CRAVING_TRACKER.md). Tested in desktop Chrome at phone size, not yet on a real phone.

## Passport Companion app
`app/index.html` is the full app: encrypted vault, all eighteen pages, one timeline, exact export preview. `docs/ROADMAP.md` lists what is built and what is not. The Android app is in `android/` and carries that same file; GitHub builds the APK on every push. Tested in a desktop browser and on emulated Android 14 and 16, not on a real phone. Not reviewed by a clinician or a security professional.
