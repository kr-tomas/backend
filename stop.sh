#!/usr/bin/env bash
set -euo pipefail

SESSION="tomas"
PORT="${SERVER_PORT:-8080}"

SCREEN_LIST="$(screen -list 2>&1 || true)"
SESSIONS="$(sed -n "s/^[[:space:]]*\([0-9][0-9]*[.]$SESSION\)[[:space:]].*/\1/p" <<< "$SCREEN_LIST")"
PIDS="$(lsof -tiTCP:"$PORT" -sTCP:LISTEN 2>/dev/null || true)"

if [ -z "$SESSIONS" ] && [ -z "$PIDS" ]; then
	echo "실행 중인 TOMAS가 없습니다."
	exit 0
fi

if [ -n "$PIDS" ]; then
	echo "포트 $PORT 점유 프로세스를 확인합니다: lsof -nP -iTCP:$PORT -sTCP:LISTEN"
	lsof -nP -iTCP:"$PORT" -sTCP:LISTEN
	echo "프로세스를 강제 종료합니다: kill -9 ${PIDS//$'\n'/ }"
	kill -9 $PIDS
fi

if [ -n "$SESSIONS" ]; then
	while IFS= read -r session; do
		screen -S "$session" -X quit
	done <<< "$SESSIONS"
fi

echo "TOMAS를 종료했습니다."
