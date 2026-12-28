#!/usr/bin/env bash
# Checks a finished APK: no permissions, not debuggable, carries app/ exactly, signed. Prints the signing fingerprint as its last line.
set -euo pipefail
B=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1); top=$(cd "$(dirname "$0")/.." && pwd); f=$1
stop() { echo "::error::$f $1" >&2; exit 1; }
info=$("$B/aapt2" dump badging "$f"); grep -E "^(package|sdkVersion|minSdkVersion|targetSdkVersion|application-label):" <<<"$info" >&2
asks=$("$B/aapt2" dump permissions "$f"); ! grep -i "permission:" <<<"$asks" >&2 || stop "asks for a permission"
! grep -q debuggable <<<"$info" || stop "is debuggable"
t=$(mktemp -d); unzip -q "$f" 'assets/*' -d "$t"; diff -r "$top/app" "$t/assets" >&2 || stop "does not carry app/ exactly"; rm -rf "$t"
"$B/apksigner" verify --print-certs "$f" | grep -oE "SHA-256 digest: [0-9a-f]{64}" | head -1 | cut -d' ' -f3
