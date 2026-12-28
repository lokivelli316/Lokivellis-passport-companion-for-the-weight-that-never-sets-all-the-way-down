# Recovery log and craving tracker
Built in `recovery.html`. Additive: `index.html` and every earlier feature stay as they are.

## The author's rules
- **One-touch entry:** For when somebody doesn't have the patience to fill out a damn questionnaire.
- **Recovery continuity:** Preserve the entire recovery history after a relapse. No deleting accomplishments or resetting the historical record.
- **Privacy:** Encrypted local storage, just like the medical vault.
- And absolutely zero shame-based notifications, punitive streak mechanics or moral judgments.
- A person should be able to open the application after relapsing without feeling like they're walking into a digital courtroom.

## How it keeps them
| Rule | What the code does | Test that guards it |
|---|---|---|
| One touch | The tap is the whole entry. Everything after it is optional. | one tap is a whole entry; double tap makes one entry |
| Continuity | Entries are only ever added. Logging a use touches no other entry. There is no counter to reset. Only the person can remove something, by hand. | logging a use erases nothing |
| Privacy | Locked means it can add but can't read. | locked phone can log but cannot read |
| No shame | No notifications. A list of banned words is checked on every screen. | no shame, no streaks, no courtroom |

## Start it
It needs an `https` address (GitHub Pages works) or `localhost`. Opened as a loose file it says "Can't save here" rather than pretend. Once opened from `https`, it works offline and can be added to the home screen, where it's only called "Passport".

## What the top line means
- **No lock set yet:** logging works, but entries are held only while the page is open.
- **Locked. You can still log:** new entries are encrypted and saved. Nothing can be read.
- **Open:** readable. Locks when you leave, or after 1 to 10 idle minutes.
- **N not saved yet:** those are still only in memory. Tap the button beside it.
- **Can't save here:** the browser refused storage. The call buttons still work.

## How the lock works
Passphrase to PBKDF2-SHA256 (600,000 rounds, random salt) to AES-256-GCM, which wraps a P-256 private key. Each entry gets its own one-time key (ECDH, HKDF-SHA256, AES-256-GCM) made from the public key alone, which is why a locked phone can still write. Entries are padded so size doesn't give away content. Five wrong tries start a growing wait, 15 minutes at most. Nothing is ever wiped. Backups are encrypted under their own passphrase and merge by entry ID.

## What it does not protect against
- Someone who has the unlocked phone and the passphrase.
- A short passphrase guessed from copied phone storage.
- Someone with the device adding false entries, since adding doesn't need the passphrase.
- Storage shows how many entries exist, though not what or when.
- Names, numbers and the support place, if "Show my people without unlocking" is on.
- Screenshots and the recent-apps picture. A web page can't block those; the Android app can.
- A court order. Encryption is not legal privilege.
- The browser clearing its own storage. Make backups.

## Not done yet
Real Android phone testing. Clinician review of the overdose wording. Independent security review. The native app with private check-back reminders and a home-screen widget. Shared timeline with the pain diary and medical vault, neither of which exists in code yet. No clinical or security certification is claimed.

## Test it
`npm i --no-save playwright && node tests/recovery.test.mjs` (needs Chrome; made-up data only). See `raidtraps/` for past bugs and `raidspray/` for the audit receipt.
