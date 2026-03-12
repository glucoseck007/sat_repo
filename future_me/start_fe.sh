#!/bin/bash

LOG_DIR="/root/web/future_me_logs/fe"
mkdir -p "$LOG_DIR"

# Navigate to the frontend directory
cd FutureMe_FE || exit

# Build the frontend
npm run build

# Start preview server with nohup, unbuffer, and log output
echo "Starting frontend preview server..."
nohup unbuffer npm run preview -- --host 0.0.0.0 >> "$LOG_DIR/fe_preview.log" 2>&1 &
