# 토스증권 종목 정보 조회

토스증권 Open API의 종목 기본 정보, 전체 상장 종목, 투자 유의 종목 응답을 공통 결과로 변환한다.

## 지원 기능

| 기능 | 토스증권 API | 제한 | 캐시 |
|---|---|---:|---|
| 종목 기본 정보 | `GET /api/v1/stocks` | 심볼 최대 200개 | 1일 |
| 전체 상장 종목 | `GET /api/v1/stocks/all` | 마켓 필수, 상태·증권 종류·보통주 여부 선택 | 1일 |
| 투자 유의 종목 | `GET /api/v1/stocks/{symbol}/warnings` | 단일 심볼 | 없음 |

종목 기본 정보와 전체 상장 종목은 별도 Caffeine 캐시로 분리한다(`maximumSize` 각각 1000, 50). 투자 유의 종목은 최신성이 중요해 캐시하지 않는다.

## HTTP API

비운영 환경에서 `/api/v1/trading/stocks` 경로로 제공한다.

| 기능 | 메서드와 경로 | 요청 파라미터 |
|---|---|---|
| 종목 기본 정보 | `GET /stocks` | `symbols` 필수, 쉼표 구분 또는 반복 파라미터 |
| 전체 상장 종목 | `GET /stocks/all` | `market` 필수, `status=ACTIVE`, `securityType`·`commonShare` 선택 |
| 투자 유의 종목 | `GET /stocks/{symbol}/warnings` | 없음 |

요청 예시는 다음과 같다.

```http
GET /api/v1/trading/stocks?symbols=005930,AAPL
GET /api/v1/trading/stocks/all?market=KOSPI&status=ACTIVE&securityType=STOCK&commonShare=true
GET /api/v1/trading/stocks/AAPL/warnings
```

`market`은 `KOSPI`, `KOSDAQ`, `NYSE`, `NASDAQ`, `AMEX`, `KR_ETC`, `US_ETC`, `securityType`은 `STOCK`, `FOREIGN_STOCK`, `DEPOSITARY_RECEIPT`, `INFRASTRUCTURE_FUND`, `REIT`, `ETF`, `FOREIGN_ETF`, `ETN`, `STOCK_WARRANTS`, `status`는 `SCHEDULED`, `ACTIVE`, `DELISTED` 중 하나다.

## 검증과 오류

- 심볼은 영문 대·소문자, 숫자, `.`, `-`만 허용하며 대문자로 정규화한다.
- 종목 기본 정보 조회 심볼이 200개를 초과하면 `SYMBOL_COUNT_EXCEEDED`를 반환한다.
- 종목 기본 정보 조회 결과가 비어 있으면 요청한 심볼이 존재하지 않는 것으로 보고 `STOCK_NOT_FOUND`를 반환한다.
- 투자 유의 종목이 없는 것은 정상 상태이며 빈 배열을 반환한다.
- 토스증권 오류와 429 응답은 `TossApiExecutor`와 `TossErrorTranslator`를 통해 `TradingException`으로 변환한다.
- Client는 조회 전용 `tossRestTemplate`, `TossRequestFactory`, 재시도 및 이벤트 추적을 사용한다.

공식 스키마 기준: 토스증권 Open API `1.2.14`, 2026-08-14 확인.
