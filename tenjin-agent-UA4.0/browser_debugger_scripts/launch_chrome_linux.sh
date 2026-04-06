#!/bin/bash

# Try to locate Chrome (Linux)
CHROME_PATH="$(which google-chrome 2>/dev/null)"

# Fallback to chromium if Chrome not found
if [ -z "$CHROME_PATH" ]; then
    CHROME_PATH="$(which chromium-browser 2>/dev/null)"
fi

# Check if Chrome/Chromium executable exists and is executable
if [ -x "$CHROME_PATH" ]; then
    # Define user data directory
    USER_DATA_DIR="chromeDebug"
    mkdir -p "$USER_DATA_DIR"

    # Launch Chrome/Chromium with remote debugging enabled
    "$CHROME_PATH" \
        --remote-debugging-port=9222 \
        --user-data-dir="$USER_DATA_DIR" &
else
    echo "Chrome or Chromium executable not found."
fi
