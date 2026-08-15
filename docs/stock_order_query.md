# 주식 주문 조회

## API

- `GET /api/v1/trading/orders`: 토스증권 계좌의 주문 목록을 조회한다.
- `GET /api/v1/trading/orders/{orderId}`: 토스증권이 발급한 주문 ID로 상세를 조회한다.

목록 조회에는 `broker`, `accountNumber`, `accountSequence`, `status`가 필요하다. `status`는 토스증권의 조회 그룹인
`OPEN` 또는 `CLOSED`이며, `symbol`, `from`, `to`, `market`, `side`, `orderStatus`, `cursor`, `limit`을 선택적으로 사용한다.
토스증권이 직접 지원하지 않는 시장·매수매도·세부 상태 조건은 응답 변환 단계에서 필터링한다.

## 처리 흐름

1. UseCase가 이벤트 추적을 시작한다.
2. 토스증권 조회 API를 호출하고 일시적인 통신 오류만 재시도한다.
3. 종목 정보 조회 결과를 결합해 종목명과 시장을 채운다.
4. `TRAD.order_history`, `order_amendment_history`, `order_cancellation_history`에서 내부 식별자와 연관 주문 ID를 조회한다.
5. 체결 수량으로 미체결 수량을 계산하고 주문 상태로 정정·취소 가능 여부를 결정한다.

토스증권에만 존재하는 주문은 `clientOrderId`와 연관 주문 ID가 `null`이다. 내부 이력이 존재하면 요청한 계좌번호와
일치할 때만 노출한다. 계좌번호와 인증 토큰은 로그에 기록하지 않는다.
