#!/usr/bin/env bash
# ==============================================================================
# Script: scripts/build-android-bundle.sh
# Purpose: Compiles BOTH signed production Release APK and Google Play AAB
#          into output/android/ and verifies their cryptographic signatures.
# ==============================================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "=== [MDM] Building Signed Android Release APK & Google Play AAB ==="

# 1. Verify signing credentials exist (never silently build unsigned Play Store releases)
if [ -z "${KEYSTORE_FILE:-}" ] && [ ! -f "$ROOT_DIR/android/signing.properties" ]; then
    echo "Error: Release signing is not configured."
    echo "Provide KEYSTORE_FILE/KEYSTORE_PASSWORD/KEY_ALIAS/KEY_PASSWORD env vars"
    echo "or create gitignored android/signing.properties before building release artifacts."
    exit 1
fi

# 2. Detect and configure Java / JDK (Prefer JDK 17 for Android Gradle Plugin)
if [ -z "${JAVA_HOME:-}" ] || [ ! -x "${JAVA_HOME}/bin/javac" ]; then
    for candidate in \
        "$HOME/.jdk/jdk-17"* \
        "$HOME/.jdk/jdk-21"* \
        /usr/lib/jvm/java-17-temurin-jdk \
        /usr/lib/jvm/temurin-17-jdk \
        /usr/lib/jvm/java-17-openjdk \
        /usr/lib/jvm/java-17 \
        "/var/lib/flatpak/app/com.google.AndroidStudio/x86_64/stable/active/files/extra/jbr" \
        "/var/lib/flatpak/app/com.jetbrains.IntelliJ-IDEA-Ultimate/x86_64/stable/active/files/jbr" \
        /usr/lib/jvm/java-*; do
        if [ -d "$candidate" ] && [ -x "$candidate/bin/javac" ]; then
            export JAVA_HOME="$candidate"
            export PATH="$JAVA_HOME/bin:$PATH"
            break
        fi
    done
fi
echo "Using JAVA_HOME: ${JAVA_HOME:-default}"

# 3. Detect Android SDK
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"

if [ ! -d "$ANDROID_HOME" ]; then
    echo "Error: Android SDK not found at '$ANDROID_HOME'. Please set ANDROID_HOME."
    exit 1
fi
echo "Using ANDROID_HOME: $ANDROID_HOME"

# 4. Ensure native Rust JNI libraries exist
JNI_LIBS_DIR="$ROOT_DIR/android/app/src/main/jniLibs"
if [ ! -f "$JNI_LIBS_DIR/arm64-v8a/libmdm_mobile.so" ] || [ ! -f "$JNI_LIBS_DIR/x86_64/libmdm_mobile.so" ]; then
    echo "Native JNI libraries missing; triggering scripts/build-android-libs.sh..."
    bash "$ROOT_DIR/scripts/build-android-libs.sh"
fi

# 5. Compile Signed Release APK + Signed Release AAB with Gradle
echo "Running Gradle assembleRelease bundleRelease..."
cd "$ROOT_DIR/android"
chmod +x gradlew
./gradlew assembleRelease bundleRelease --no-daemon

APK_PATH="$ROOT_DIR/android/app/build/outputs/apk/release/app-release.apk"
AAB_PATH="$ROOT_DIR/android/app/build/outputs/bundle/release/app-release.aab"

if [ ! -f "$APK_PATH" ]; then
    echo "Error: Expected signed APK output not found at $APK_PATH"
    exit 1
fi

if [ ! -f "$AAB_PATH" ]; then
    echo "Error: Expected signed AAB output not found at $AAB_PATH"
    exit 1
fi

OUTPUT_DIR="$ROOT_DIR/output/android"
mkdir -p "$OUTPUT_DIR"
rm -f "$OUTPUT_DIR/app-release-unsigned.apk"
cp "$APK_PATH" "$OUTPUT_DIR/app-release.apk"
cp "$AAB_PATH" "$OUTPUT_DIR/app-release.aab"

# 6. Verify signatures on BOTH APK and AAB
APKSIGNER="$(find "$ANDROID_HOME/build-tools" -name apksigner 2>/dev/null | sort -V | tail -n 1 || true)"
if [ -n "$APKSIGNER" ]; then
    echo "Verifying APK signature with apksigner..."
    "$APKSIGNER" verify --print-certs "$OUTPUT_DIR/app-release.apk"
fi

if command -v jarsigner >/dev/null 2>&1; then
    echo "Verifying AAB signature with jarsigner..."
    JARSIGNER_OUT="$(jarsigner -verify "$OUTPUT_DIR/app-release.aab" 2>&1)"
    echo "$JARSIGNER_OUT" | head -n 5
    if ! echo "$JARSIGNER_OUT" | grep -q "jar verified"; then
        echo "Error: AAB signature verification failed!"
        exit 1
    fi
fi

# 7. Update SHA-256 checksums
(
    cd "$OUTPUT_DIR"
    files=()
    [ -f app-release.apk ] && files+=(app-release.apk)
    [ -f app-release.aab ] && files+=(app-release.aab)
    [ -f app-debug.apk ] && files+=(app-debug.apk)
    sha256sum "${files[@]}" > SHA256SUMS.txt
)

echo "=========================================================="
echo "SUCCESS: Signed Release APK & Google Play AAB ready:"
echo "Signed APK: $OUTPUT_DIR/app-release.apk ($(du -h "$OUTPUT_DIR/app-release.apk" | cut -f1))"
echo "Signed AAB: $OUTPUT_DIR/app-release.aab ($(du -h "$OUTPUT_DIR/app-release.aab" | cut -f1))"
echo "Checksums:  $OUTPUT_DIR/SHA256SUMS.txt"
echo "=========================================================="
