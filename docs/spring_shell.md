# Spring Shell UI

REST API와 같은 Application UseCase를 `local`, `dev` 프로필의 터미널에서 실행한다.

## 실행

```bash
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

애플리케이션이 시작되면 `help`로 전체 명령을 확인한다.

JLine 기반 UI가 색상 프롬프트, 명령 자동완성, 영구 히스토리와 `Ctrl-R` 검색을 제공한다.

처음 시작할 때 고객이 없으면 닉네임과 이메일을 필수로 입력받아 DB에 고객을 생성한다.
이후에는 닉네임이 포함된 환영 화면과 EMAIL, Toss 인증정보, 자동매매 LLM 설정 상태를 출력한다.
증권사와 LLM이 미등록이면 등록에 필요한 Shell 명령을 출력한다.
증권사 인증정보 등록이 완료되면 토스증권 계좌를 조회해 `Account`에 자동 저장한다.

```text
tomas ❯ help
tomas ❯ help trading order-place
```

## 입력 규칙

- 옵션은 `--option value` 형식으로 입력한다.
- 종목과 이메일 목록은 쉼표로 구분한다.
- 날짜는 `2026-08-23`, 일시는 `2026-08-23T21:00:00+09:00` 형식을 사용한다.
- Enum 값은 `help <command>`에 표시된 대문자 값을 사용한다.
- 증권사 `client-secret`은 명령줄 옵션으로 받지 않고 실행 중 숨김 입력으로 요청한다.

## 예시

```text
tomas ❯ analysis fear-greed
tomas ❯ exchange rate --base USD --quote KRW --amount 100
tomas ❯ trading prices --symbols AAPL,MSFT
tomas ❯ trading candles --symbol AAPL --interval 1d --count 30
tomas ❯ trading holdings --account-sequence 1 --symbol AAPL
tomas ❯ report portfolio --account-sequence 1
tomas ❯ customer register --nickname 토마스 --email customer@example.com
tomas ❯ customer broker-register --customer-id <id> --broker TOSS --client-id <id>
Client secret:
```

주문 명령은 기존 `broker.order.enabled` 안전장치를 그대로 적용한다.
