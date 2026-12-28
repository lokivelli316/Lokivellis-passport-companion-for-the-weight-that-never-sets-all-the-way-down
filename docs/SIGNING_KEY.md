# Making the permanent key, on your phone
The key is how Android knows an update really came from you. Every version of Passport gets signed with the same one, so updates install over the old app and your records stay put.

- **Lose the key** and no update can ever install over the app you have. You would have to make a backup inside the app, remove it, and start with a new one.
- **Never paste the key or its password in a chat**, with me or anybody. Nobody needs to see it.
- You do this once. About eight short steps. Stop anywhere and pick it up later.

Do each step, look for the "You should see" line, then go on.

## 1. Get Termux
Install Termux from f-droid.org (the Play Store one is limited). Open it.

## 2. Get the tools
Type this and press Enter. It takes a few minutes. If it asks a question, press Enter.
```
pkg update -y && pkg install -y openjdk-17 gh
```
**You should see:** the `$` come back, with no line starting with `E:`.

## 3. Pick the password
Make up a long one, four or five random words with no spaces. Write it on paper before you type it anywhere.

## 4. Make the key
```
cd ~ && keytool -genkeypair -alias passport -keyalg RSA -keysize 4096 -validity 36500 -storetype PKCS12 -keystore passport-key.p12 -dname "CN=Passport Companion"
```
It asks for the password twice. **Nothing shows while you type. That is normal.**
**You should see:** a line that says it is generating a key pair, then the `$`.
If it says the alias already exists, stop: you already have a key. Do not make another.

## 5. Check it opens
```
keytool -list -v -keystore passport-key.p12 | grep SHA256:
```
Type the password. **You should see:** `SHA256:` and a long row of letters and numbers. That row is the fingerprint. It is not secret. Copy it into the chat so I can lock the builds to it.

## 6. Back it up in two places
```
termux-setup-storage
```
Tap Allow. Then:
```
cp passport-key.p12 ~/storage/downloads/
```
Now open your Files app, find `passport-key.p12` in Downloads, and copy it to **two** places that are not this phone. A USB stick and your own cloud drive are fine. The file is locked by the password, so keep the password somewhere else: the paper, or a password manager.
When both copies are there, delete the one in Downloads.

## 7. Hand it to GitHub, locked
Sign in. Choose GitHub.com, HTTPS, and "Login with a web browser", then type the short code it shows you.
```
gh auth login
```
Then these two, one at a time. The first sends the key. The second asks you to paste the password, and hides it.
```
base64 -w0 passport-key.p12 | gh secret set PASSPORT_KEYSTORE_B64 -R lokivelli316/Lokivellis-passport-companion-for-the-weight-that-never-sets-all-the-way-down
```
```
gh secret set PASSPORT_KEYSTORE_PASSWORD -R lokivelli316/Lokivellis-passport-companion-for-the-weight-that-never-sets-all-the-way-down
```
**You should see:** a check mark and "Set Actions secret" after each one. GitHub can use them to build, but nobody can read them back, not even you.

## 8. Sign Termux back out
```
gh auth logout
```
Tell me "both secrets are in." The next build makes **Passport.apk**, the real one.

## After that
- `android/signing-cert.sha256` holds the fingerprint. If a build ever has a different key, or none, it stops instead of making an app that can't update.
- **Passport TEST** and **Passport** are two separate apps. Nothing moves between them by itself.
