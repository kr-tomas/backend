# Spring Shell UI

REST API와 같은 Application UseCase를 `local`, `dev` 프로필의 터미널에서 실행한다.

## 실행

```bash
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

애플리케이션이 시작되면 `help`로 전체 명령을 확인한다.

```text
shell:> help
shell:> help trading order-place
```

## 입력 규칙

- 옵션은 `--option value` 형식으로 입력한다.
- 종목과 이메일 목록은 쉼표로 구분한다.
- 날짜는 `2026-08-23`, 일시는 `2026-08-23T21:00:00+09:00` 형식을 사용한다.
- Enum 값은 `help <command>`에 표시된 대문자 값을 사용한다.
- 증권사 `client-secret`은 명령줄 옵션으로 받지 않고 실행 중 숨김 입력으로 요청한다.

## 예시

```text
shell:> analysis fear-greed
shell:> exchange rate --base USD --quote KRW --amount 100
shell:> trading prices --symbols AAPL,MSFT
shell:> trading candles --symbol AAPL --interval 1d --count 30
shell:> trading holdings --account-sequence 1 --symbol AAPL
shell:> report portfolio --account-sequence 1
shell:> customer broker-register --customer-id <id> --broker TOSS --client-id <id>
Client secret:
```

주문 명령은 기존 `broker.order.enabled` 안전장치를 그대로 적용한다.
