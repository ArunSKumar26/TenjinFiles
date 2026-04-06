#!/bin/bash

# Define Edge path
EDGE_PATH="/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"

# Fallback for Linux
if [ ! -f "$EDGE_PATH" ]; then
    EDGE_PATH="$(which microsoft-edge)"
fi

if [ -f "$EDGE_PATH" ]; then
    USER_DATA_DIR="edgeDebug"
    mkdir -p "$USER_DATA_DIR"

    "$EDGE_PATH" \
        --remote-debugging-port=9222 \
        --user-data-dir="$USER_DATA_DIR" &
else
    echo "Edge executable not found."
fi

