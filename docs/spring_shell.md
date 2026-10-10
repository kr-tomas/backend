# Spring Shell UI

REST API와 같은 Application UseCase를 `local`, `dev` 프로필의 터미널에서 실행한다.

## 실행

```bash
./run.sh local
./run.sh -b local
./run.sh shell
./stop.sh
```

`./run.sh local`은 현재 터미널에서 실행하고, `./run.sh -b local`은 UTF-8 `screen` 세션에서 백그라운드로 실행한다. 백그라운드 실행은 `./run.sh shell`로 Shell에 접속하고 `exit` 또는 `Ctrl+A`, `D`로 현재 접속만 분리한다. `./stop.sh`는 저장된 PID에서 실제 리스닝 포트를 찾아 출력한 뒤 애플리케이션을 종료하며, 기동 실패 확인은 `build/tomas.log`를 사용한다.

방향키 선택 UI에는 실제 TTY가 필요하므로 Gradle `bootRun`이나 IDE 일반 출력 콘솔 대신 `./run.sh shell`을 사용한다.

애플리케이션이 시작되면 `help`로 전체 명령을 확인한다.

JLine 기반 UI가 색상 프롬프트와 명령 자동완성을 제공한다.
실제 TTY에서는 명령 결과가 상단 스크롤 영역에 출력되고 입력 프롬프트는 하단에 유지된다.
입력 영역 아래 상태 줄에는 현재 활성 고객 닉네임을 `현재 사용자`로 표시한다.

처음 시작할 때 고객이 없으면 닉네임과 이메일을 필수로 입력받아 DB에 고객을 생성한다.
이후에는 닉네임이 포함된 환영 화면과 EMAIL, Toss 인증정보, 자동매매 LLM 설정 상태를 `status`와 같은 패널로 출력한다.
기동 시 생성하거나 조회한 고객은 현재 Shell의 활성 고객으로 유지된다. `customer use`로 등록 고객 목록에서
다른 고객을 선택할 수 있고, 이후 고객 조회·증권사·LLM·정기 작업 명령은 활성 고객 ID를 자동으로 사용한다.
증권사와 LLM이 미등록이면 등록에 필요한 Shell 명령을 출력한다.
증권사 인증정보 등록이 완료되면 토스증권 계좌를 조회해 `Account`에 자동 저장한다.
기동 후에는 `status` 명령으로 고객, 지원 증권사·LLM, 자동매매 LLM, 등록 계좌 수, 정기 작업 상태를 다시 확인한다.
민감한 인증정보는 출력하지 않으며 상태 화면에는 계좌번호를 표시하지 않는다. `account find` 선택 화면에서는 계좌를 구분할 수 있도록 실제 계좌번호와 가상계좌번호를 표시한다.
출력은 `common.shell.ShellPanel`이 그리는 테두리 패널이며 등록 여부를 초록·노랑으로 구분한다.
모든 명령 실행 결과도 `common.shell.ShellOutput`을 통해 동일한 패널 안에 표시한다.
색상과 테두리 문자는 터미널이 지원하지 않으면 자동으로 제거된다.

```text
tomas ❯ status
╭─ TOMAS 설정 상태 ──────────────────────────────╮
│ 고객                  토마스                   │
│ EMAIL                 등록됨                   │
│ 등록 계좌             2개                      │
├─ 증권사 인증정보 ──────────────────────────────┤
│ TOSS                  등록됨                   │
│ KIWOOM                미등록                   │
│ KOREA_INVESTMENT      미등록                   │
├─ LLM 설정 ─────────────────────────────────────┤
│ CHATGPT               등록됨                   │
│ CLAUDE                미등록                   │
│ GEMINI                미등록                   │
│ 자동매매 선택         CHATGPT                  │
├─ 정기 작업 ────────────────────────────────────┤
│ MACROECONOMIC_REPORT  등록됨                   │
├─ 등록 명령 ────────────────────────────────────┤
│ LLM                   customer llm-register    │
╰────────────────────────────────────────────────╯
```

```text
tomas ❯ help
tomas ❯ help trading order-place
tomas ❯ status
tomas ❯ customer current
tomas ❯ customer use
```

## 입력 규칙

- 명령어만 실행하면 필요한 값을 순서대로 입력하는 대화형 화면이 열린다.
- 선택 항목은 방향키로 이동하고 `Enter`로 확정한다.
- 고객·계좌·에이전트 세션처럼 기존 항목을 참조하는 명령은 ObjectId를 직접 입력하지 않고 번호가 표시된 목록에서 선택한다.
- 실제 증권사 계좌는 증권사 OPEN API 조회 결과로만 저장한다. `account register`, `account update`, `account delete`는 실제 계좌 하위의 가상계좌만 생성·수정·제거한다.
- `account find`는 `증권사 / 계좌번호 / 계좌명` 순서의 트리로 실제 계좌와 하위 가상계좌를 함께 표시하며, 실제 계좌와 가상계좌 모두 번호로 선택해 상세 조회할 수 있다.
- OPEN API 계좌 동기화 시 원화 매수 가능 금액을 실제 계좌 잔액으로 저장하고, 가상계좌 초기 잔액은 항상 0원으로 생성한다.
- `account transfer`는 같은 실제 계좌와 그 하위 가상계좌 사이에서만 잔액을 이동한다. 다른 실제 계좌 계층, 잔액 초과, 0원 이하 이체는 거부한다.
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
tomas ❯ account find
tomas ❯ account register
tomas ❯ account update
tomas ❯ account delete
tomas ❯ account transfer

등록할 증권사
> 토스증권 (필수)
  키움증권 (준비중)
  한국투자증권 (준비중)
```

`account register`는 활성 고객의 실제 계좌와 서버가 제공하는 계좌 종류를 선택한 뒤 가상계좌명을 입력한다.
현재 계좌 종류는 `01 - 기본 계좌`이며, 가상계좌번호는 선택한 증권사의 기관코드와 과목코드로 자동 생성한다.
`account find` 상세 화면은 JSON 대신 계좌 구분, 증권사, 계좌번호, 계좌명, 잔액, 가상계좌와 보유 종목을 전용 폼으로 표시한다.

토스증권 인증정보가 이미 있으면 `토스증권 (등록됨)`으로 표시한다. 현재 실제 연동을 지원하지 않는
키움증권과 한국투자증권은 선택할 수 없도록 `준비중`으로 표시한다.

주문 명령은 기존 `broker.order.enabled` 안전장치를 그대로 적용한다.

## 오류 안내

명령 실행이 실패하면 `common.shell.ShellCommandErrorAspect`가 모든 Shell 명령의 예외를 한 곳에서 처리한다.
명령별 try/catch를 두지 않으며 화면에는 Java 스택 트레이스와 예외 원본 메시지를 출력하지 않는다.
출력은 실행 결과와 같은 패널이며 명령 이름, 오류 코드, 사용자 메시지, 다음 조치를 표시한다.
원인 예외는 `local`, `dev` 프로필의 DEBUG 로그에만 남는다.

```text
tomas ❯ exchange rate
╭─ 실행 실패 ────────────────────────────────────╮
│ 명령        exchange rate                      │
│ 오류 코드   SHEL00004                          │
│ 원인        외부 서비스 연동에 실패했습니다.   │
│ 조치        잠시 후 다시 실행: `exchange rate` │
╰────────────────────────────────────────────────╯
```

| 오류 코드 | 구분 | 다음 조치 |
| --- | --- | --- |
| `SHEL00001` | 입력 취소 (`Ctrl-C`) | 같은 명령 재실행 |
| `SHEL00002` | 입력 종료 (`Ctrl-D`) | 같은 명령 재실행 |
| `SHEL00003` | 잘못된 입력 값 | 입력 값 확인 후 재실행 |
| `SHEL00004` | 외부 API·파일 입출력 실패 | 잠시 후 재실행 |
| `SHEL00005` | 데이터 저장소 실패 | 잠시 후 재실행 |
| 업무 오류 코드 | 프로젝트 `GlobalException` | `status`로 설정 확인 후 재실행 |
| `GLOB00001` | 분류되지 않은 오류 | 재실행, DEBUG 로그에서 원인 확인 |

사용자에게 보이는 문구는 미리 정의된 오류 코드 메시지만 사용하므로 API key, token, 계좌번호가 화면에 노출되지 않는다.
이 처리는 Shell 전용 설정(`ShellConfig`)에만 등록해 REST API 예외 처리에는 영향을 주지 않는다.

## 명령 목록

| 영역 | 명령 |
| --- | --- |
| 설정 상태 | `status` |
| 분석·환율 | `analysis fear-greed`, `analysis reference-rates`, `exchange rate` |
| 고객·계좌 | `customer register`, `customer find`, `customer use`, `customer current`, `customer broker-register`, `customer llm-register`, `customer auto-trading-llm`, `customer scheduled-job`, `account find`, `account register`, `account update`, `account delete`, `account transfer` |
| AI Agent | `agent start`, `agent send`, `agent find` |
| 증권 조회 | `trading accounts`, `trading balance`, `trading holdings`, `trading markets`, `trading market`, `trading prices`, `trading candles`, `trading trades`, `trading orderbook`, `trading price-limits`, `trading stocks`, `trading stocks-all`, `trading warnings` |
| 주문 | `trading orders`, `trading order`, `trading order-place`, `trading order-amend`, `trading order-cancel` |
| 리포트·알림 | `report macroeconomic`, `report portfolio`, `report markdown`, `report pdf`, `report email`, `email send` |

REST API와 Shell은 동일한 `application.port.in` UseCase를 호출하며 Shell 내부에 비즈니스 로직을 중복하지 않는다.
