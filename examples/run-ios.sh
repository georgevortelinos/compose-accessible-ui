#!/bin/sh
# Runs the example on a booted iPhone simulator, without an Xcode project.
# Usage: ./run-ios.sh <simulator id or "booted"> [page] [greek]
# Pages: book, bookbefore, card, wishes, app, poster, slip, shelf
set -e
cd "$(dirname "$0")"
device="$1"; shift
./gradlew -q :shared:linkDebugFrameworkIosSimulatorArm64
app=build/LibraryExample.app
mkdir -p "$app"
xcrun -sdk iphonesimulator swiftc iosApp/LibraryExample.swift -parse-as-library \
    -target arm64-apple-ios15.0-simulator -module-cache-path build/swift \
    -F shared/build/bin/iosSimulatorArm64/debugFramework -framework Shared \
    -o "$app/LibraryExample"
cat > "$app/Info.plist" <<'PLIST'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0"><dict>
<key>CFBundleIdentifier</key><string>example.library</string>
<key>CFBundleExecutable</key><string>LibraryExample</string>
<key>CFBundleName</key><string>Library example</string>
<key>CFBundlePackageType</key><string>APPL</string>
<key>CFBundleShortVersionString</key><string>1</string>
<key>CFBundleVersion</key><string>1</string>
<key>MinimumOSVersion</key><string>15.0</string>
<key>LSRequiresIPhoneOS</key><true/>
<key>CFBundleSupportedPlatforms</key><array><string>iPhoneSimulator</string></array>
<key>UIDeviceFamily</key><array><integer>1</integer></array>
<key>UIApplicationSceneManifest</key><dict>
<key>UIApplicationSupportsMultipleScenes</key><true/><key>UISceneConfigurations</key><dict/></dict>
<key>UILaunchScreen</key><dict/>
<key>CADisableMinimumFrameDurationOnPhone</key><true/>
</dict></plist>
PLIST
xcrun simctl install "$device" "$app"
xcrun simctl launch --terminate-running-process "$device" example.library "$@"
