#!/usr/bin/env bash
# Turns the two GitHub Secrets (KEY, PASS) into a temporary key file at $1. Prints the path if there is a key, nothing if there isn't one yet.
set -euo pipefail
stop() { echo "::error::$1" >&2; exit 1; }
if [ -z "${KEY:-}" ] && [ -z "${PASS:-}" ]; then
  [ ! -f "$(dirname "$0")/signing-cert.sha256" ] || stop "The permanent key is missing from GitHub Secrets. Not building with any other key."
  echo "No permanent key yet. Building the test app only." >&2; exit 0
fi
[ -n "${KEY:-}" ] && [ -n "${PASS:-}" ] || stop "Only one of the two signing secrets is set. Both are needed."
umask 077
printf '%s' "$KEY" | tr -d '[:space:]' | base64 -d > "$1" 2>/dev/null || stop "PASSPORT_KEYSTORE_B64 was not copied completely."
export PASS
keytool -list -keystore "$1" -storepass:env PASS -alias passport > /dev/null 2>&1 || stop "The password does not open the key, or the key was not copied completely."
echo "$1"
