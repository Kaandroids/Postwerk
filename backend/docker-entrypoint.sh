#!/bin/sh
# Postwerk backend entrypoint.
#
# JWT_SECRET and ENCRYPTION_KEY are required. When they are not set (the usual case on a
# self-hosted install), random ones are generated on first start and kept in $POSTWERK_SECRETS_DIR,
# which the compose file puts on a volume so they survive restarts and upgrades.
#
# Keep that volume: ENCRYPTION_KEY encrypts the stored mailbox passwords, and without it they
# cannot be decrypted.
set -eu

SECRETS_DIR="${POSTWERK_SECRETS_DIR:-/data/secrets}"

# load_or_create VAR FILE BYTES: use $VAR if set, else the stored value, else a new random one.
load_or_create() {
    var="$1"; file="$SECRETS_DIR/$2"; bytes="$3"
    eval "current=\${$var:-}"
    if [ -n "$current" ]; then
        return
    fi
    if [ ! -s "$file" ]; then
        mkdir -p "$SECRETS_DIR"
        (umask 077 && head -c "$bytes" /dev/urandom | base64 | tr -d '\n' > "$file")
        echo "postwerk: generated $var (stored in $file)"
    fi
    export "$var=$(cat "$file")"
}

load_or_create JWT_SECRET jwt_secret 48
load_or_create ENCRYPTION_KEY encryption_key 32

exec java -XX:MaxRAMPercentage=75.0 -jar /app/app.jar "$@"
