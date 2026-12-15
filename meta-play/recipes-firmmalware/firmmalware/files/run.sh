#!/bin/bash

# Usage:
#   ./check_and_run.sh <python_script> <serial_port>

if [ $# -lt 2 ]; then
    echo "Usage: $0 <python_script> <serial_port>"
    exit 1
fi

PYTHON_SCRIPT="$1"
SERIAL_PORT="$2"
CLOUD_DIR="./cloud"

# Find first .json and .bin in cloud dir
JSON_FILE=$(find "$CLOUD_DIR" -maxdepth 1 -type f -name "*.json" | head -n 1)
BINARY_FILE=$(find "$CLOUD_DIR" -maxdepth 1 -type f -name "*.bin" | head -n 1)

if [ -z "$JSON_FILE" ]; then
    echo " No JSON file found in directory: $CLOUD_DIR"
    exit 1
fi

if [ -z "$BINARY_FILE" ]; then
    echo " No binary (.bin) file found in directory: $CLOUD_DIR"
    exit 1
fi

echo " Found JSON file: $JSON_FILE"
echo " Found binary file: $BINARY_FILE"

# Run rpi.py and pass the binary file
if ! python3 rpi.py "$BINARY_FILE" "$JSON_FILE"; then
    echo "rpi.py script failed. Exiting."
    exit 1
fi

# Check jq
if ! command -v jq &> /dev/null; then
    echo " 'jq' is not installed."
    exit 1
fi

# Check that python script exists
if [ ! -f "$PYTHON_SCRIPT" ]; then
    echo " Python script not found: $PYTHON_SCRIPT"
    exit 1
fi
JSON_DIR="./json_output"
JSON_FILE=$(find "$JSON_DIR" -maxdepth 1 -type f -name "*.json" | head -n 1)
# Extract approval
APPROVED=$(jq '.approved' "$JSON_FILE")

if [[ "$APPROVED" =~ ^[0-9]+$ && "$APPROVED" -ge 1 ]]; then
    echo " Approved count is $APPROVED. Running $PYTHON_SCRIPT..."
    python3 "$PYTHON_SCRIPT" "$BINARY_FILE" "$SERIAL_PORT"

else
    echo " Not approved. Skipping $PYTHON_SCRIPT. Approved = $APPROVED"
    exit 0
fi
rm -r "$JSON_DIR"
