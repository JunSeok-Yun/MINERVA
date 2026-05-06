#!/bin/bash

echo "Executor Daemon Started."
echo "Mode: Idle, waiting for 'docker exec' commands."
echo "----------------------------------------------------"

# `tail -f /dev/null` is another common alternative.
while true; do
  sleep 3600
done
