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
  "originalOrderId": "original-order-id",
  "orderId": "toss-amended-order-id",
  "status": "SUCCESS",
  "acceptedAt": "2026-08-14T00:00:00Z"
}
```

정정 요청은 기존 `TRAD.order_history` 행의 정정 상태를 `READY`로 변경한 뒤 `SUCCESS` 또는 `FAILED`로 갱신한다. 응답이 없거나 5xx이면 재시도하지 않고 `ORDER_RESULT_UNCERTAIN`으로 기록한다.
응답의 `orderId`는 애플리케이션이 생성한 ID가 아니라 토스증권이 정정 성공 시 새로 발급한 주문 ID다. 정정 성공 후 `broker_order_id`를 이 값으로 교체하고 기존 값은 `original_broker_order_id`에 보관한다.
동일 원주문의 동시 정정은 비관적 잠금으로 차단하며, 성공한 정정 주문을 다시 정정할 때는 새 `orderId`를 사용한다.
