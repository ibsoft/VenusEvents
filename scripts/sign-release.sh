#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
sdk_dir="${ANDROID_HOME:-/home/ioannisb/Android/Sdk}"
bt="$sdk_dir/build-tools/37.0.0"
"$bt/zipalign" -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk app/build/outputs/apk/release/aligned.apk
"$bt/apksigner" sign --ks /home/ioannisb/.android/debug.keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out release/VenusEvents-1.0.0-release.apk app/build/outputs/apk/release/aligned.apk
"$bt/apksigner" verify --verbose --print-certs release/VenusEvents-1.0.0-release.apk
"$bt/zipalign" -c -p 4 release/VenusEvents-1.0.0-release.apk
