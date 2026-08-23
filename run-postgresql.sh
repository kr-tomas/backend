#!/usr/bin/env bash
set -euo pipefail

NAME="${POSTGRES_CONTAINER_NAME:-tomas-postgresql}"
PORT="${POSTGRES_PORT:-5432}"
DATABASE="${POSTGRES_DB:-tomas}"
DB_USER="${POSTGRES_USER:-tomas}"
DB_PASSWORD="${POSTGRES_PASSWORD:-tomas}"

if ! command -v docker >/dev/null 2>&1; then
	echo "Docker가 설치되어 있지 않습니다." >&2
	exit 1
fi

if docker container inspect "$NAME" >/dev/null 2>&1; then
	docker start "$NAME" >/dev/null
else
	docker run --detach \
		--name "$NAME" \
		--restart unless-stopped \
		--publish "$PORT:5432" \
		--env POSTGRES_DB="$DATABASE" \
		--env POSTGRES_USER="$DB_USER" \
		--env POSTGRES_PASSWORD="$DB_PASSWORD" \
		--volume "$NAME-data:/var/lib/postgresql/data" \
		postgres:17-alpine >/dev/null
fi

echo "PostgreSQL 실행 완료: jdbc:postgresql://localhost:$PORT/$DATABASE (user: $DB_USER)"
