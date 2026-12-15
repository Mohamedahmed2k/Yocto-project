#!/usr/bin/env bash

cd "$(dirname "$0")"

# Enable multicast
route add -host 224.224.224.245 dev lo 2>/dev/null

# Export vsomeip environment
export VSOMEIP_CONFIGURATION="./vsomeip.json"
export VSOMEIP_APPLICATION_NAME="SECURE_SOMEIP_SERVER"
export VSOMEIP_BASE_PATH=/tmp
export VSOMEIP_ROUTING_HOST=1

# Set local library path (this will include .so files)
export LD_LIBRARY_PATH=.:$LD_LIBRARY_PATH

# Start the server
./server
