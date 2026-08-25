#!/usr/bin/env bash
set -euo pipefail

PROFILE="${1:-local}"
SESSION="tomas"

case "$PROFILE" in
	local|dev|prod) ;;
	*)
		echo "지원하지 않는 프로필입니다: $PROFILE (local|dev|prod 중 선택)" >&2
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

if [ -z "$SCREEN_SESSION" ]; then
	echo "SPRING_PROFILES_ACTIVE=$PROFILE 로 애플리케이션을 백그라운드에서 실행합니다."
	./gradlew --quiet bootJar
	screen -dmS "$SESSION" java -Dspring.profiles.active="$PROFILE" -jar build/libs/tomas-0.0.1-SNAPSHOT.jar
	SCREEN_SESSION="$SESSION"
fi

echo "TOMAS Shell에 접속합니다. 백그라운드 전환: Ctrl+A, D"
exec screen -r "$SCREEN_SESSION"
