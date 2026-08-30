#!/usr/bin/env bash
set -euo pipefail

SESSION="tomas"
PID_FILE="build/tomas.pid"

SCREEN_LIST="$(screen -list 2>&1 || true)"
SESSIONS="$(sed -n "s/^[[:space:]]*\([0-9][0-9]*[.]$SESSION\)[[:space:]].*/\1/p" <<< "$SCREEN_LIST")"
PIDS=""

if [ -f "$PID_FILE" ] \
	&& kill -0 "$(cat "$PID_FILE")" 2>/dev/null \
	&& ps -p "$(cat "$PID_FILE")" -o command= | grep -Eq "tomas-.*[.]jar"; then
	PIDS="$(cat "$PID_FILE")"
elif [ -n "$SESSIONS" ]; then
	while IFS= read -r session; do
		PIDS="$(printf '%s\n%s' "$PIDS" "$(pgrep -P "${session%%.*}" 2>/dev/null || true)")"
	done <<< "$SESSIONS"
	PIDS="$(sed '/^$/d' <<< "$PIDS")"
fi

if [ -z "$SESSIONS" ] && [ -z "$PIDS" ]; then
	echo "실행 중인 TOMAS가 없습니다."
	exit 0
fi

if [ -n "$PIDS" ]; then
	while IFS= read -r pid; do
		echo "TOMAS 리스닝 포트를 확인합니다: lsof -nP -a -p $pid -iTCP -sTCP:LISTEN"
		lsof -nP -a -p "$pid" -iTCP -sTCP:LISTEN || echo "PID $pid 에서 리스닝 포트를 찾지 못했습니다."
	done <<< "$PIDS"
	echo "TOMAS 프로세스를 강제 종료합니다: kill -9 ${PIDS//$'\n'/ }"
	kill -9 $PIDS 2>/dev/null || true
fi

if [ -n "$SESSIONS" ]; then
	while IFS= read -r session; do
		screen -S "$session" -X quit
	done <<< "$SESSIONS"
fi

rm -f "$PID_FILE"
echo "TOMAS를 종료했습니다."
