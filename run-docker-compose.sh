#!/usr/bin/env bash
set -euo pipefail

ENV_FILE=".env.dev"
CREATE_ENV_FILE=false
REQUIRED_VARIABLES=(
	BROKER_TOSS_CLIENT_ID
	BROKER_TOSS_CLIENT_SECRET
	MAIL_USERNAME
	MAIL_PASSWORD
)

if [ -f "$ENV_FILE" ]; then
	cat "$ENV_FILE"
	printf '1) 기존 파일 사용\n2) 해당 파일 새로 생성\n3) 종료\n'
	read -r -p "선택 [1-3]: " choice
	case "$choice" in
		1) ;;
		2) CREATE_ENV_FILE=true ;;
		3) exit 0 ;;
		*) echo "올바른 번호를 입력하세요." >&2; exit 1 ;;
	esac
fi

if [ -f "$ENV_FILE" ] && [ "$CREATE_ENV_FILE" = false ]; then
	set -a
	. "$ENV_FILE"
	set +a
else
	: > "$ENV_FILE"
	for variable in "${REQUIRED_VARIABLES[@]}"; do
		unset "$variable"
	done
fi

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

if [ "$CREATE_ENV_FILE" = true ]; then
	for variable in "${REQUIRED_VARIABLES[@]}"; do
		printf '%s=%q\n' "$variable" "${!variable}" >> "$ENV_FILE"
	done
fi

if ! command -v docker >/dev/null 2>&1; then
	echo "Docker가 설치되어 있지 않습니다." >&2
	exit 1
fi

if ! docker info >/dev/null 2>&1; then
	echo "Docker가 실행 중이지 않습니다." >&2
	exit 1
fi

docker compose --env-file "$ENV_FILE" up --build
