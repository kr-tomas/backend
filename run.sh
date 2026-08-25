#!/usr/bin/env bash
set -euo pipefail

COMMAND="${1:-local}"
SESSION="tomas"

case "$COMMAND" in
	local|dev|prod) PROFILE="$COMMAND" ;;
	shell) ;;
	*)
		echo "지원하지 않는 명령입니다: $COMMAND (local|dev|prod|shell 중 선택)" >&2
		exit 1
		;;
esac

if ! command -v java >/dev/null 2>&1; then
	echo "JDK 21이 설치되어 있지 않습니다. java 명령을 찾을 수 없습니다." >&2
	exit 1
fi

if ! command -v screen >/dev/null 2>&1; then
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

if [ -z "$SCREEN_SESSION" ]; then
	echo "SPRING_PROFILES_ACTIVE=$PROFILE 로 애플리케이션을 백그라운드에서 실행합니다."
	./gradlew --quiet bootJar
	screen -T xterm-256color -dmS "$SESSION" java -Dspring.profiles.active="$PROFILE" -jar build/libs/tomas-0.0.1-SNAPSHOT.jar
	SECONDS=0
	until [[ "$(screen -list 2>&1 || true)" == *".$SESSION"* ]]; do
		if [ "$SECONDS" -ge 10 ]; then
			echo "TOMAS 시작에 실패했습니다." >&2
			exit 1
		fi
		sleep 1
	done
fi

echo "TOMAS가 백그라운드에서 실행 중입니다. Shell 접속: ./run.sh shell"
