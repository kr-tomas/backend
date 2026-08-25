#!/usr/bin/env bash
set -euo pipefail

SESSION="tomas"

SCREEN_LIST="$(screen -list 2>&1 || true)"
SESSIONS="$(sed -n "s/^[[:space:]]*\([0-9][0-9]*[.]$SESSION\)[[:space:]].*/\1/p" <<< "$SCREEN_LIST")"

if [ -z "$SESSIONS" ]; then
	echo "실행 중인 TOMAS가 없습니다."
	exit 0
fi

while IFS= read -r session; do
	screen -S "$session" -X quit
done <<< "$SESSIONS"
echo "TOMAS를 종료했습니다."
