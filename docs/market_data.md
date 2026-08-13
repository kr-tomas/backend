# 토스증권 시세 정보 조회

토스증권 Open API의 현재가, 캔들, 체결, 호가, 가격 제한 응답을 국내·미국 시장 공통 결과로 변환한다.

## 지원 기능

| 기능 | 토스증권 API | 제한 | 캐시 |
|---|---|---:|---|
| 현재가 | `GET /api/v1/prices` | 심볼 최대 200개 | 1초 |
| 캔들 | `GET /api/v1/candles` | 최대 200봉, `1m`·`1d` | 1분봉 1분, 일봉 1일 |
| 최근 체결 | `GET /api/v1/trades` | API 기준 최대 50건 | 없음 |
| 호가 | `GET /api/v1/orderbook` | 단일 심볼 | 없음 |
| 가격 제한 | `GET /api/v1/price-limits` | 단일 심볼 | 없음 |

모든 Caffeine 캐시는 `maximumSize=1000`을 적용한다. 현재가·캔들만 캐시하고 실시간성이 높은 체결·호가와 조회 비용이 낮은 가격 제한은 직접 조회한다.

## 검증과 오류

- 심볼은 영문 대·소문자, 숫자, `.`, `-`만 허용하며 대문자로 정규화한다.
- 현재가 심볼이 200개를 초과하면 `SYMBOL_COUNT_EXCEEDED`를 반환한다.
- 캔들 주기는 `1m`, `1d`만 허용하며 최대 200봉을 조회한다.
- 토스증권 오류와 429 응답은 `TossApiExecutor`와 `TossErrorTranslator`를 통해 `TradingException`으로 변환한다.
- Client는 조회 전용 `tossRestTemplate`, `TossRequestFactory`, 재시도 및 이벤트 추적을 사용한다.

## 시간 기준

토스증권 응답의 ISO-8601 오프셋 시각은 결과에서 `Instant`로 변환한다. 캔들 페이지의 `nextBefore`는 다음 요청에 그대로 사용할 수 있도록 `OffsetDateTime`으로 유지한다.

공식 스키마 기준: 토스증권 Open API `1.2.14`, 2026-08-13 확인.
