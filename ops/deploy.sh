#!/bin/sh
set -eu

candidate=${1:?Usage: sh ops/deploy.sh IMAGE}
mkdir -p reports
existing=$(docker compose ps -q app)
previous=''
if [ -n "$existing" ]; then
    previous=$(docker inspect --format '{{.Config.Image}}' "$existing")
fi

if APP_IMAGE="$candidate" docker compose up -d --no-deps --wait --wait-timeout 90 app \
    && curl -fsS http://127.0.0.1:8080/actuator/health -o reports/health.json
then
    exit 0
fi

if [ -n "$previous" ] && [ "$previous" != "$candidate" ]; then
    printf 'Smoke test failed. Restoring %s\n' "$previous" >&2
    APP_IMAGE="$previous" docker compose up -d --no-deps --wait --wait-timeout 90 app
fi
exit 1
