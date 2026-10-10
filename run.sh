#!/usr/bin/env bash
set -euo pipefail

BACKGROUND=false
if [ "${1:-}" = "-b" ]; then
	BACKGROUND=true
	shift
fi

COMMAND="${1:-local}"
SESSION="tomas"
LOG_FILE="build/tomas.log"
SCREEN_CONFIG="build/tomas.screenrc"
PID_FILE="build/tomas.pid"

case "$COMMAND" in
	local|dev|prod) PROFILE="$COMMAND" ;;
	shell) ;;
	*)
		echo "사용법: ./run.sh [-b] [local|dev|prod] 또는 ./run.sh shell" >&2
		exit 1
		;;
esac

if [ "$COMMAND" = "shell" ] && [ "$BACKGROUND" = true ]; then
	echo "shell 명령에는 -b 옵션을 사용할 수 없습니다." >&2
	exit 1
fi

if ! command -v java >/dev/null 2>&1; then
	echo "JDK 21이 설치되어 있지 않습니다. java 명령을 찾을 수 없습니다." >&2
	exit 1
fi

if { [ "$BACKGROUND" = true ] || [ "$COMMAND" = "shell" ]; } && ! command -v screen >/dev/null 2>&1; then
	echo "screen 명령이 필요합니다." >&2
	exit 1
fi

JAVA_VERSION="$(java -version 2>&1 | head -n 1 | grep -oE '"[0-9]+' | tr -d '"')"
if [ "$JAVA_VERSION" -lt 21 ]; then
	echo "JDK 21 이상이 필요합니다. 현재 버전: $JAVA_VERSION" >&2
	exit 1
fi

SCREEN_LIST="$(screen -list 2>&1 || true)"
SCREEN_SESSION="$(sed -n "s/^[[:space:]]*\([0-9][0-9]*[.]$SESSION\)[[:space:]].*/\1/p" <<< "$SCREEN_LIST" | head -n 1)"

if [ "$COMMAND" = "shell" ]; then
	if [ -z "$SCREEN_SESSION" ]; then
		echo "실행 중인 TOMAS가 없습니다. 먼저 ./run.sh local 을 실행하세요." >&2
		exit 1
	fi
	exec screen -r "$SCREEN_SESSION"
fi

if [ -f "$PID_FILE" ] \
	&& kill -0 "$(cat "$PID_FILE")" 2>/dev/null \
	&& ps -p "$(cat "$PID_FILE")" -o command= | grep -Eq "tomas-.*[.]jar"; then
	echo "TOMAS가 이미 실행 중입니다. PID: $(cat "$PID_FILE")" >&2
	exit 1
fi

./gradlew --quiet bootJar

if [ "$BACKGROUND" = false ]; then
	echo "SPRING_PROFILES_ACTIVE=$PROFILE 로 애플리케이션을 실행합니다."
	echo "$$" > "$PID_FILE"
	exec java -Dspring.profiles.active="$PROFILE" -jar build/libs/tomas-0.0.1-SNAPSHOT.jar
fi

if [ -z "$SCREEN_SESSION" ]; then
	echo "SPRING_PROFILES_ACTIVE=$PROFILE 로 애플리케이션을 백그라운드에서 실행합니다."
	: > "$LOG_FILE"
	SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
	printf 'logfile %s\nlogfile flush 0\ndeflog on\n' "$SCRIPT_DIR/$LOG_FILE" > "$SCREEN_CONFIG"
	screen -c "$SCREEN_CONFIG" -T xterm-256color -dmS "$SESSION" bash -c 'echo $$ > "$1"; exec java -Dspring.profiles.active="$2" -jar "$3"' _ "$SCRIPT_DIR/$PID_FILE" "$PROFILE" "$SCRIPT_DIR/build/libs/tomas-0.0.1-SNAPSHOT.jar"
	SECONDS=0
	until grep -q "Started TomasApplication" "$LOG_FILE"; do
		if [[ "$(screen -list 2>&1 || true)" != *".$SESSION"* ]]; then
			echo "TOMAS가 종료되었습니다. 로그: $LOG_FILE" >&2
			exit 1
		fi
		if [ "$SECONDS" -ge 30 ]; then
			echo "TOMAS 시작 시간이 초과되었습니다. 로그: $LOG_FILE" >&2
			exit 1
		fi
		sleep 1
	done
fi

echo "TOMAS가 백그라운드에서 실행 중입니다. Shell 접속: ./run.sh shell"
