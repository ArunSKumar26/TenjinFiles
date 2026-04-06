#!/bin/bash

# Define Chrome path (macOS example)
CHROME_PATH="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

# Fallback: Linux example
if [ ! -f "$CHROME_PATH" ]; then
    CHROME_PATH="$(which google-chrome)"
fi

# Verify Chrome path exists
if [ -f "$CHROME_PATH" ]; then
    # Define user data dir and ensure it exists
    USER_DATA_DIR="chromeDebug"
    mkdir -p "$USER_DATA_DIR"

    # Launch Chrome with remote debugging
    "$CHROME_PATH" \
        --remote-debugging-port=9222 \
        --user-data-dir="$USER_DATA_DIR" &
else
    echo "Chrome executable not found."
fi

