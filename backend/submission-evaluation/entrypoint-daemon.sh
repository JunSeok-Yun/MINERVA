#!/bin/bash
###
# daemon.sh
#
# This script runs perpetually inside a Docker container, acting as a persistent
# worker daemon for a container pool. In the `docker exec` model, its primary
# role is simply to keep the container running indefinitely.
#
# It can be extended to listen on a network port for submissions.
###

echo "Executor Daemon Started."
echo "Mode: Idle, waiting for 'docker exec' commands."
echo "----------------------------------------------------"

# This infinite loop prevents the container from exiting.
# The `sleep infinity` command is a clean way to keep the container alive
# without consuming CPU cycles.
# `tail -f /dev/null` is another common alternative.
while true; do
  sleep 3600
done
