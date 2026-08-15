# ADR-0007: 토스증권 환율 소스는 trading 모듈에 자체 보유한다

- 상태: Accepted
- 날짜: 2026-08-15
- 결정자: Claude (AI Agent)
- 버전: v1

---

## 1. 배경

이슈 #22는 토스증권 Open API의 환율 조회(`GET /api/v1/exchange-rate`) 연동을 요구하며, 착수 전 환율 소스의 소유 모듈을 결정하고 그 근거를 ADR로 남기도록 명시한다.

현재 환율은 `exchange` 모듈(Naver)만 보유한다. 후보안은 다음 두 가지다.

- 안 A. `exchange` 모듈에 토스 환율 Port 구현체를 추가하고 우선순위·폴백을 둔다.
- 안 B. 토스 환율은 `trading` 모듈 안에 두고 `exchange` 모듈은 그대로 둔다.

## 2. 검토

### 2.1 모듈 경계(ADR-0002)

토스증권 API 호출에 필요한 인증·헤더·재시도·오류 변환 인프라(`TossBrokerAuthTokenProvider`, `TossRequestFactory`, `TossApiExecutor`, `TossErrorTranslator`, `TossBrokerProperties`)는 모두 `trading.adapter.out.broker.toss` 내부 구현체이며, 다른 모듈에 Public API로 공개되어 있지 않다.

안 A를 택하면 `exchange` 모듈이 이 인프라를 사용하기 위해 `trading`의 내부 Adapter를 직접 참조하거나(ADR-0002 6항 위반), 동일한 토스 인증·재시도·오류 변환 인프라를 `exchange` 모듈에 중복 구현해야 한다. 두 방식 모두 `exchange` 모듈이 증권사(Toss) 연동이라는 `trading`의 책임을 나눠 갖게 되어 모듈 경계를 흐린다.

### 2.2 기존 코드의 신호

`trading.domain.exception.TradingErrorCode`에는 이미 `EXCHANGE_RATE_NOT_FOUND`(BROK00016), `UNSUPPORTED_CURRENCY`(BROK00011)가 정의되어 있고, `TossBrokerProperties`에는 `broker.toss.path.marketInfo.exchangeRate` 설정이 이미 존재한다. 즉 토스 환율은 처음부터 `trading` 모듈(BROK 오류 코드 체계) 소유로 설계되어 있었다.

### 2.3 폴백의 실효성

증권사 환산 환율(주문·평가금액 계산용)과 시장 조회용 환율(Naver, 리포트 표시용)은 사용 목적이 다르다. 증권사 주문 계산에는 해당 증권사가 실제로 적용하는 환율을 그대로 사용해야 하므로, `exchange` 모듈의 일반 환율로 대체(폴백)하는 것은 계산 기준을 바꾸는 것이라 안전하지 않다. 폴백이 의미 있는 조합이 아니므로 안 A의 핵심 이점(우선순위·폴백)이 실질적으로 성립하지 않는다.

## 3. 결정

**안 B를 채택한다.** 토스 환율 조회는 `trading` 모듈 내부에 `BrokerExchangeRatePort` / `TossExchangeRateAdapter` / `TossExchangeRateClient`로 자체 구현하며, `exchange` 모듈(Naver)은 변경하지 않는다.

- `trading`은 계속 `common`에만 의존하고, `exchange`도 계속 `common`에만 의존한다. 두 모듈 사이의 `allowedDependencies`와 Named Interface는 변경하지 않는다.
- 토스 환율은 주문·계좌 평가 등 증권사 계산에 사용하고, `exchange`(Naver) 환율은 리포트 등 일반 시세 표시에 사용하는 것으로 용도를 분리한다.
- 두 소스를 하나의 Port로 통합하는 폴백 요구가 실제로 생기면, 그때 별도 ADR로 통합 방식(예: `exchange` 모듈이 두 Port를 조합하는 상위 Port를 갖는 방식)을 다시 결정한다.

## 4. 결과

- `trading.application.port.out.BrokerExchangeRatePort`, `trading.application.command.FindExchangeRateCommand`, `trading.application.result.ExchangeRateResult`를 추가한다.
- `trading.adapter.out.broker.toss.exchangerate` 패키지에 `TossExchangeRateClient`/`TossExchangeRateAdapter`/`TossExchangeRateRequest`/`TossExchangeRateResponse`를 추가한다.
- `TossErrorTranslator`에 `exchange-rate-not-found → EXCHANGE_RATE_NOT_FOUND`, `invalid-request → UNSUPPORTED_CURRENCY` 매핑을 추가한다.
- `exchange` 모듈은 변경하지 않는다.
