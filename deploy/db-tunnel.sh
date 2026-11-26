#!/usr/bin/env sh
set -eu

ENV_FILE="${ENV_FILE:-$(dirname "$0")/../.env}"
if [ -f "$ENV_FILE" ]; then
  set -a
  . "$ENV_FILE"
  set +a
fi

: "${SSH_HOST:?SSH_HOST belum diisi}"
: "${SSH_USER:?SSH_USER belum diisi}"
SSH_PORT="${SSH_PORT:-22}"
LOCAL_PORT="${TUNNEL_LOCAL_PORT:-15432}"
REMOTE_HOST="${SSH_REMOTE_DB_HOST:-localhost}"
REMOTE_PORT="${SSH_REMOTE_DB_PORT:-5432}"

ASKPASS="$(mktemp)"
trap 'rm -f "$ASKPASS"' EXIT
printf '#!/bin/sh\nprintf "%%s\\n" "$SSH_PASSWORD"\n' > "$ASKPASS"
chmod 700 "$ASKPASS"

echo "Tunnel 127.0.0.1:${LOCAL_PORT} -> ${REMOTE_HOST}:${REMOTE_PORT} lewat ${SSH_USER}@${SSH_HOST}:${SSH_PORT}"
SSH_PASSWORD="${SSH_PASSWORD:-}" SSH_ASKPASS="$ASKPASS" SSH_ASKPASS_REQUIRE=force DISPLAY="${DISPLAY:-:0}" \
  ssh -N \
    -o ExitOnForwardFailure=yes \
    -o ServerAliveInterval=30 \
    -o StrictHostKeyChecking=accept-new \
    -L "127.0.0.1:${LOCAL_PORT}:${REMOTE_HOST}:${REMOTE_PORT}" \
    -p "$SSH_PORT" "${SSH_USER}@${SSH_HOST}"
