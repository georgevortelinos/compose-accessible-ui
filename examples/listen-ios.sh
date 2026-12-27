#!/bin/sh
# Prints what VoiceOver says on a page, on an iPhone simulator with iOS 27 or newer.
# Usage: ./listen-ios.sh <simulator id> [page] ["button to press"]
# Run ./run-ios.sh first, so that the app is installed. Needs Xcode 27.
# For another app: APP=its.bundle.id ./listen-ios.sh <simulator id>
cd "$(dirname "$0")/listen" || exit 1
device="$1"
log=$(mktemp)
# XCTest gives the words for each step. Announcements are only in VoiceOver's own log.
xcrun simctl spawn "$device" log stream --level debug --style compact --predicate \
    '(process == "vot" AND eventMessage CONTAINS "OutputRequest") OR eventMessage BEGINSWITH "LISTEN "' > "$log" 2>/dev/null &
stream=$!
trap 'kill $stream 2>/dev/null; wait $stream 2>/dev/null; rm -f "$log"' EXIT
TEST_RUNNER_APP="${APP:-example.library}" TEST_RUNNER_PAGE="$2" TEST_RUNNER_PRESS="$3" \
    xcodebuild test -project Listen.xcodeproj -scheme ListenTests -destination "id=$device" \
    -derivedDataPath ../build/listen 2>&1 | grep -E '^SAYS|error:' | sed 's/^SAYS /  /'
[ -z "$3" ] || awk '
    /LISTEN press/ { on = 1; printf "press:" }
    /LISTEN next/ { printf "\nnext:" }
    /LISTEN end/ { on = 0; print "" }
    on && /^Action:/ { sub(/^Action: /, ""); if ($0 != "\047\047") printf " %s", $0 }' "$log"
