# 주식 주문 API

## 주문 접수

`POST /api/v1/trading/orders`

운영 환경에서는 `broker.order.enabled=true`일 때 토스증권 주문 API를 호출한다. `local`, `dev`에서는 실제 API를 호출하지 않고 99% 성공, 1% 실패의 모의 결과를 반환한다.

### 요청

```json
{
  "broker": "TOSS",
  "accountNumber": "1234567890",
  "accountSequenceNumber": 1,
  "market": "KOSPI",
  "symbol": "005930",
  "side": "BUY",
  "orderType": "LIMIT",
  "quantity": 1,
  "price": 70000,
  "currency": "KRW",
  "requestId": "order-20260813-001"
}
```

- `accountNumber`: 최대 20자. 주문 이력에 실제 계좌번호로 저장한다.
- `accountSequenceNumber`: 토스증권 `X-Tossinvest-Account` 헤더에 사용한다.
- `requestId`: 최대 36자, 영문·숫자·`-`·`_`만 허용한다.
- `LIMIT`: 양수 `price`가 필수다.
- `MARKET`: `price`를 전달하지 않는다.
- 국내 시장은 `KRW`, 미국 시장은 `USD`를 사용한다.

### 응답

HTTP `202 Accepted`

```json
{
  "orgEventId": "2026081300000000TRAD...00",
  "requestId": "order-20260813-001",
  "brokerOrderId": "SIM-6d334ec7-4691-3f11-9227-7f5f9a9a5f58",
  "orderStatus": "SUCCESS",
  "acceptedAt": "2026-08-13T00:00:00Z"
}
```

비운영 성공 응답의 `brokerOrderId`는 `SIM-`으로 시작하며 같은 `requestId`에는 같은 값이 생성된다. 모의 실패는 `ORDER_SIMULATION_FAILED`로 처리하며 주문 이력은 `FAILED`로 갱신한다.

## 처리 순서

1. 요청 값과 주문 유형을 검증한다.
2. 이벤트 원거래 ID를 생성한다.
3. `TRAD.order_history`에 `READY` 상태를 저장한다.
4. 운영은 실제 주문, 비운영은 모의 주문을 실행한다.
5. 결과에 따라 주문 이력을 `SUCCESS` 또는 `FAILED`로 갱신한다.
