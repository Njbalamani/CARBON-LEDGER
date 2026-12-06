#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

build=0
down=0
for arg in "$@"; do
  case "$arg" in
    --build) build=1 ;;
    --down)  down=1 ;;
    *) echo "Unknown option: $arg"; exit 1 ;;
  esac
done

if [ ! -f .env ]; then
  cp deploy.env.example .env
  echo "Created .env from deploy.env.example - update DB_PASSWORD, JWT_SECRET and ENCRYPTION_KEY."
fi

if [ "$down" -eq 1 ]; then
  docker compose down
  exit $?
fi

if [ "$build" -eq 1 ]; then
  docker compose build
fi

docker compose up -d
docker compose ps

echo
echo "Frontend: http://localhost/"
echo "Backend : http://localhost:8080"
echo "API docs: http://localhost:8080/api/docs"
