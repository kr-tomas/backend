# 주식 주문 취소 API

## 요청

`POST /api/v1/trading/orders/{orderId}/cancellations`

```json
{
  "broker": "TOSS",
  "accountSequenceNumber": 1,
  "quantity": 5
}
```

- `orderId`: 토스증권이 발급한 원주문 ID
- `quantity`: 취소 수량. 생략하면 남은 미체결 수량 전체를 취소한다.
- 취소 전에 원주문을 조회해 `PENDING`, `PARTIAL_FILLED` 상태와 잔여 수량을 확인한다.
- 비운영 환경에서는 실제 취소 API를 호출하지 않고 주문 시뮬레이터를 사용한다.

## 응답

성공 시 `202 Accepted`를 반환한다.

```json
{
  "orgEventId": "2026081500000000TRAD...00",
  "originalOrderId": "original-order-id",
  "orderId": "toss-cancelled-order-id",
  "status": "SUCCESS",
  "acceptedAt": "2026-08-15T00:00:00Z"
}
```

취소 요청은 주문과 1:1 관계인 `TRAD.order_cancellation_history`를 `READY`로 저장한 뒤 `SUCCESS` 또는 `FAILED`로 갱신한다. 응답의 `orderId`는 토스증권이 취소 성공 시 발급한 주문 ID다.

동일 원주문의 중복 취소는 차단한다. 정정 또는 취소가 진행 중이면 같은 주문의 다른 변경 요청도 차단한다. 실패한 취소만 같은 원주문 ID로 다시 요청할 수 있다.
