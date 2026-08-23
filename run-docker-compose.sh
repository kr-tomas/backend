#!/usr/bin/env bash
set -euo pipefail

REQUIRED_VARIABLES=(
	BROKER_TOSS_CLIENT_ID
	BROKER_TOSS_CLIENT_SECRET
	MAIL_USERNAME
	MAIL_PASSWORD
)

for variable in "${REQUIRED_VARIABLES[@]}"; do
	while [ -z "${!variable:-}" ]; do
		if [[ "$variable" == *PASSWORD || "$variable" == *SECRET ]]; then
			read -r -s -p "$variable: " value
			echo
		else
			read -r -p "$variable: " value
		fi
		printf -v "$variable" '%s' "$value"
	done
	export "$variable"
done

if ! command -v docker >/dev/null 2>&1; then
	echo "Docker가 설치되어 있지 않습니다." >&2
	exit 1
fi

if ! docker info >/dev/null 2>&1; then
	echo "Docker가 실행 중이지 않습니다." >&2
	exit 1
fi

docker compose up --build
