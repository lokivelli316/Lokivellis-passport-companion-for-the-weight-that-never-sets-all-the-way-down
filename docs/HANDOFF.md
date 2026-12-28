# Handoff to Claude Code: finish the APK
The features live in one file, `app/index.html`. It works alone in a browser. Your job is the Android shell around that same file, the GitHub build, and the holds below. Read `CLAUDE.md` first. The owner works from his phone and wants plain language.

**Status:** the shell is in `android/`, the build in `.github/workflows/android.yml`, the phone test in `tests/emulator.mjs`. Still open: the permanent key (`docs/SIGNING_KEY.md`), the holds at the bottom, and a real phone.

Things worth knowing:
- `applicationId` is `com.lokivelli.passport`. Never change it, and never rename the workflow file: both would stop updates.
- Android 8 or newer, with an up-to-date Android System WebView (93+). Older gets a plain message instead of a blank screen.
- `visibilitychange` does fire when the app is hidden (tested). The shell also locks the page itself the moment the person leaves.
- The phone key is made once. If it ever goes missing the app refuses, rather than quietly making a new one.
- A phone's own font size setting is ignored on purpose. The page has its own, 16 to 40.

## Do not
- Edit root `index.html` or `recovery.html`. They stay as they are.
- Fork the HTML for Android. The APK loads `app/` as it is, so the two cannot drift.
- Write medical wording. The Red-Flag Door text is waiting on the author.
- Merge the pull request.

## How the app keeps things
- Records are only ever added. Row types: `entry`, `rev` (correction), `line` (Truth Gate move, fix or ruling), `arch` (archive on/off), `pass` (custom passport). `fold()` builds what is on screen.
- PIN to PBKDF2-SHA256 (600,000) to AES-256-GCM, wrapping a P-256 private key. Each row is sealed to the public key (ECDH, HKDF-SHA256 with info `passport-companion/1`, AES-GCM), which is why a locked phone can still write. IndexedDB `passport-companion`, stores `meta` and `sealed`.
- `meta/front` holds only the ER fields and people the user switched on. `meta/pick` holds which ones.

## The bridge the page already uses
Add it with `addJavascriptInterface(obj, "PassportNative")` before loading. All calls are synchronous.
| Call | Must do |
|---|---|
| `wrap(base64)` returns base64 | AES-GCM encrypt with a non-exportable Android Keystore key, return IV plus ciphertext |
| `unwrap(base64)` returns base64 | The reverse. Throw if the key is missing |
| `saveFile(name, mime, base64)` | Open the system "save as" screen (`ACTION_CREATE_DOCUMENT`) and write the bytes |
| `print(jobName)` | `PrintManager` with `webView.createPrintDocumentAdapter(jobName)`. Must run on the UI thread |

`window.passportBack()` returns `false` when the back button should leave the app. A mock of this bridge is in the "phone shell" test.

## Android shell checklist
- No `INTERNET` permission. Serve `app/` through `WebViewAssetLoader` on `https://appassets.androidplatform.net` so Web Crypto and IndexedDB work. Refuse every other address.
- JavaScript and DOM storage on; file and content access off; WebView debugging off in release.
- `tel:` opens `ACTION_DIAL`, `sms:` opens `ACTION_SENDTO`. Never place a call.
- `onShowFileChooser` for bringing a backup in.
- `allowBackup="false"` and data extraction rules that exclude everything.
- Hide the app from the recent-apps picture (`setRecentsScreenshotEnabled(false)` on Android 13+, `FLAG_SECURE` below).
- App label "Passport". Icons are in `app/`. Handle rotation without reloading the page.
- Check that `visibilitychange` fires when the app goes to the background. If it does not, call `lock()` from `onStop`, except while the save, print or file screen is open.

## Build and signing
- GitHub Actions builds on push and offers the APK as a download. Run an emulator test: set a PIN, save, force-stop, reopen, unlock, read it back.
- One permanent signing key, kept in GitHub Secrets. Walk the owner through making it in Termux (`pkg install openjdk-17`, `keytool -genkeypair`) and backing it up in two places. Never commit it, never ask him to paste it in a chat.
- Until that key exists, build a separate test app (`applicationIdSuffix ".test"`), so nobody's records end up under a throwaway key.

## Holds
1. Group-Prep ZIP: the original four files have not been found.
2. Red-Flag Door text: the author's to paste in or approve.
3. Clinician review of safety wording. Independent security review.
4. Real phone testing.

## Test
`npm i --no-save playwright && node tests/companion.test.mjs && node tests/recovery.test.mjs` (needs Chrome; made-up data only). Then run V1 raidspray at the commit named in `CLAUDE.md`, and update `raidtraps/`.
