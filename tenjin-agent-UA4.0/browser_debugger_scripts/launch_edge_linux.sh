#!/bin/bash

# Define Edge path (common Linux install location)
EDGE_PATH="$(which microsoft-edge)"

# Verify Edge path exists
if [ -f "$EDGE_PATH" ] || [ -x "$EDGE_PATH" ]; then
    # Define user data directory
    USER_DATA_DIR="edgeDebug"
    mkdir -p "$USER_DATA_DIR"

    # Launch Edge with remote debugging enabled
    "$EDGE_PATH" \
        --remote-debugging-port=9223 \
        --user-data-dir="$USER_DATA_DIR" &
else
    echo "Microsoft Edge executable not found."
fi
