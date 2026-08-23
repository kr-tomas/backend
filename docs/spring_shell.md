# Spring Shell UI

REST API와 같은 Application UseCase를 `local`, `dev` 프로필의 터미널에서 실행한다.

## 실행

```bash
./run.sh local
```

방향키 선택 UI에는 실제 TTY가 필요하므로 Gradle `bootRun`이나 IDE 일반 출력 콘솔 대신 `run.sh`를 사용한다.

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

- 명령어만 실행하면 필요한 값을 순서대로 입력하는 대화형 화면이 열린다.
- 선택 항목은 방향키로 이동하고 `Enter`로 확정한다.
- API key, client secret 같은 비밀값은 화면에 마스킹한다.
- 종목과 이메일 목록은 쉼표로 구분한다.
- 날짜는 `2026-08-23`, 일시는 `2026-08-23T21:00:00+09:00` 형식을 사용한다.

## 예시

```text
tomas ❯ analysis fear-greed
tomas ❯ exchange rate
tomas ❯ trading prices
tomas ❯ report portfolio
tomas ❯ customer broker-register

등록할 증권사
> 토스증권 (필수)
  키움증권 (준비중)
  한국투자증권 (준비중)
```

토스증권 인증정보가 이미 있으면 `토스증권 (등록됨)`으로 표시한다. 현재 실제 연동을 지원하지 않는
키움증권과 한국투자증권은 선택할 수 없도록 `준비중`으로 표시한다.

주문 명령은 기존 `broker.order.enabled` 안전장치를 그대로 적용한다.
