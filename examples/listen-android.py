#!/usr/bin/env python3
"""Prints what TalkBack says on a page, on a running Android emulator.

Usage: ./listen-android.py [page] ["button to press"]
For another app: APP=its.id/.MainActivity ./listen-android.py

The emulator needs TalkBack: images with Google Play have it. Once per emulator, open the settings
of TalkBack, then Advanced settings, Developer settings, Log output level, and choose VERBOSE.
TalkBack then writes everything it says into the log, so do this only on an emulator.

The swipes go through the emulator's console, like a finger. TalkBack does not see `adb input`.
"""
import os
import re
import socket
import subprocess
import sys
import time

APP = os.environ.get("APP", "example.library/.android.MainActivity")
SDK = os.environ.get("ANDROID_HOME", os.path.expanduser("~/Library/Android/sdk"))
TALKBACK = "com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService"
SERVICES = ["settings", "put", "secure", "enabled_accessibility_services"]


def adb(*words):
    return subprocess.run([f"{SDK}/platform-tools/adb", "-e", *words], capture_output=True, text=True).stdout


class Finger:
    def __init__(self):
        port = int(adb("get-serialno").strip().split("-")[1])
        self.console = socket.create_connection(("localhost", port))
        time.sleep(0.2)
        self.console.recv(9999)
        with open(os.path.expanduser("~/.emulator_console_auth_token")) as token:
            self.send("auth " + token.read().strip())
        width, height = re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size"))[-1]
        self.width, self.height = int(width), int(height)

    def send(self, command):
        self.console.sendall((command + "\n").encode())
        self.console.recv(9999)

    def touch(self, x, down):
        self.send(f"event mouse {int(self.width * x)} {self.height // 2} 0 {int(down)}")

    def swipe_right(self):
        for step in range(9):
            self.touch(0.25 + step / 16, True)
            time.sleep(0.012)
        self.touch(0.75, False)

    def double_tap(self):
        for _ in range(2):
            self.touch(0.5, True)
            time.sleep(0.04)
            self.touch(0.5, False)
            time.sleep(0.08)


def spoken(wait=0.8, limit=15):
    """Waits until TalkBack has finished and says nothing new, then returns its words."""
    start, before, since = time.time(), None, time.time()
    while time.time() - start < limit:
        lines = adb("logcat", "-d", "-v", "raw", "-e", "Speaking fragment|No next item").split("\n")
        # The log also names every adb command, so this search finds itself.
        log = [line for line in lines if line.startswith(("SpeechControllerImpl", "Speaking", "No next"))]
        if log != before:
            before, since = log, time.time()
        busy = bool(log) and "Speaking fragment" in log[-1]
        if time.time() - since > (4 if busy else wait):  # a sentence that was interrupted has no end
            break
        time.sleep(0.1)
    adb("logcat", "-c")
    return re.findall(r'Speaking fragment text="(.*?)", utteranceId', "\n".join(before or []))


def show(name, words):
    print(f"{name:>6}: " + " | ".join(words), flush=True)
    return words


def main():
    page = sys.argv[1] if len(sys.argv) > 1 else ""
    button = sys.argv[2] if len(sys.argv) > 2 else None
    finger = Finger()
    adb("shell", "am", "force-stop", APP.split("/")[0])
    # TalkBack is on before the app opens, as it is for the people who need it.
    adb("shell", *SERVICES, TALKBACK)
    adb("shell", "settings", "put", "secure", "accessibility_enabled", "1")
    time.sleep(3)
    spoken()
    try:
        adb("shell", "am", "start", "-W", "-n", APP, *(["--es", "page", page] if page else []))
        first = show("opens", spoken(wait=2))
        if not first:
            sys.exit("Nothing heard. Is TalkBack's log output level VERBOSE?")
        start = first[-1] if len(first) == 1 or not first[-1].startswith("Double-tap") else first[-2]
        for _ in range(60):
            finger.swipe_right()
            words = show("", spoken())
            if button and any(button in it for it in words):
                finger.double_tap()
                show("press", spoken(wait=2))
                finger.swipe_right()
                show("next", spoken())
                break
            if start in words:  # after the last item, TalkBack begins again at the top
                break
    finally:
        adb("shell", *SERVICES, '""')


if __name__ == "__main__":
    main()
