# 시장 운영 정보 API

국내(`KR`)·미국(`US`) 시장의 영업일, 현재 운영 상태, 정규장 시간과 다음 개장 시각을 조회한다. 모든 시각은 ISO-8601 UTC `Instant`로 반환한다.

## API

- `GET /api/v1/trading/markets?date=2026-05-07`: 지원하는 모든 시장 조회
- `GET /api/v1/trading/markets/{marketCode}?date=2026-05-07`: 지정한 시장 조회
- `date`를 생략하면 각 시장 현지 시간대의 현재 일자를 사용한다.
- Controller는 `@NonProductionProfile`이므로 `local`, `dev` 프로필에서만 활성화된다.

```json
{
  "marketCode": "KR",
  "country": "KR",
  "zoneId": "Asia/Seoul",
  "baseDate": "2026-05-07",
  "businessDay": true,
  "status": "REGULAR_MARKET",
  "tradable": true,
  "regularOpenAt": "2026-05-07T00:00:00Z",
  "regularCloseAt": "2026-05-07T06:30:00Z",
  "nextOpenAt": "2026-05-08T00:00:00Z"
}
```

## 동작

1. 시장·기준 일자로 Caffeine 캐시를 조회한다.
2. 캐시가 없으면 토스증권 시장 캘린더 API를 호출하고 결과를 캐시한다.
3. 휴장일은 `HOLIDAY`, 영업일의 세션 밖은 `CLOSED`, 거래 시간은 세션명으로 상태를 반환한다.
4. 외부 조회가 실패하면 과거 일정으로 대체하지 않고 예외를 전파한다.
