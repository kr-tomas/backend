# 주식 주문 정정 API

## 요청

`POST /api/v1/trading/orders/{orderId}/amendments`

```json
{
  "broker": "TOSS",
  "accountSequenceNumber": 1,
  "orderType": "LIMIT",
  "quantity": 5,
  "price": 70000
}
```

- `orderId`: 토스증권이 발급한 원주문 ID
- 지정가는 `price`가 필수이며 시장가는 `price`를 보내지 않는다.
- 가격 또는 수량 중 실제 변경값이 있어야 한다.
- 정정 전에 원주문을 조회해 `PENDING`, `PARTIAL_FILLED` 상태와 잔여 수량을 확인한다.
- 비운영 환경에서는 실제 정정 API를 호출하지 않고 기존 주문 시뮬레이터를 사용한다.

## 응답

성공 시 `202 Accepted`를 반환한다.

```json
{
  "orgEventId": "2026081400000000TRAD...00",
  "requestId": "TOSS20260814000000001A0001ABCDEFGHI",
  "originalOrderId": "original-order-id",
  "amendedOrderId": "amended-order-id",
  "status": "SUCCESS",
  "acceptedAt": "2026-08-14T00:00:00Z"
}
```

정정 요청은 `TRAD.order_amendment_history`에 `READY`로 먼저 저장한 뒤 `SUCCESS` 또는 `FAILED`로 갱신한다. 응답이 없거나 5xx이면 재시도하지 않고 `ORDER_RESULT_UNCERTAIN`으로 기록한다.
동일 `orderId`는 한 번만 정정할 수 있으며 동시 요청도 DB 유일 제약으로 차단한다. 이후 다시 정정하려면 응답의 `amendedOrderId`를 사용한다.
