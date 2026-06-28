# TOSS0001: 토스증권 Open API 분석

- 상태: Draft
- 날짜: 2026-06-24
- 작성자: Sei Kim
- 버전: v1

---

# 1. 목적

본 문서는 토스증권 Open API를 분석하고 TOMAS 프로젝트에 적용하기 위한 기술 문서이다.

토스증권 Open API의 기능, 인증 방식, API 카테고리 및 TOMAS 아키텍처 적용 방향을 정리한다.

공식 문서를 Source of Truth로 사용한다.

---

# 2. 공식 문서

### Developer Portal

```text
https://developers.tossinvest.com/docs
```

### Open API Base URL

```text
https://openapi.tossinvest.com
```

---

# 3. 특징

토스증권 Open API는 REST 기반 Open API이다.

주요 특징은 다음과 같다.

- OAuth2 Client Credentials 사용
- OpenAPI Specification 제공
- REST API 기반
- 국내 주식 지원
- 미국 주식 지원
- 계좌 조회 지원
- 주문 API 지원
- 주문 정정 및 취소 지원
- Market Data 제공
- OpenAPI JSON 제공
- llms.txt 제공
- AI 친화적 문서 구조

---

# 4. 인증 방식

OAuth2 Client Credentials 방식을 사용한다.

```text
Client Id
Client Secret
        ↓
POST /oauth2/token
        ↓
Access Token
        ↓
Bearer Token 사용
```

토큰 발급 예시

```http
POST /oauth2/token
```

응답

```json
{
  "access_token": "...",
  "expires_in": 3600
}
```

Application Service는 토큰 발급 API를 직접 호출하지 않는다.

토큰 관리는 Adapter Out에서 처리한다.

---

# 5. API 카테고리

토스증권 Open API는 크게 다음 카테고리로 구성된다.

## Auth

인증

- Access Token 발급

---

## Market Data

시세 정보

- 현재가
- 호가
- 체결 정보
- 캔들
- 상한가
- 하한가

---

## Stock Info

종목 정보

- 종목 기본 정보
- 매수 유의 사항

---

## Market Info

시장 정보

- 환율
- 장 운영 일정
- 휴장일

---

## Account

계좌 및 자산

- 계좌 조회
- 보유 종목 조회
- 자산 조회

---

## Order

주문

- 주문 생성
- 주문 정정
- 주문 취소
- 주문 조회
- 주문 가능 금액 조회
- 매도 가능 수량 조회
- 수수료 조회

---

# 6. TOMAS 적용 대상

TOMAS에서는 다음 기능을 사용한다.

## Trading

### 주문

- 매수
- 매도
- 정정
- 취소

### 계좌

- 계좌 조회
- 보유 종목 조회

### 주문 상태

- 미체결 조회
- 주문 상세 조회

---

## Analysis

### 시세

- 현재가
- 캔들
- 체결 정보

### 시장 정보

- 환율
- 장 일정

---

# 7. 예상 Port 구조

Application Layer

```java
public interface AccountPort {

	AccountResult getAccount(GetAccountCommand command);

}
```

```java
public interface OrderPort {

	OrderResult buy(BuyOrderCommand command);

	OrderResult sell(SellOrderCommand command);

}
```

```java
public interface MarketDataPort {

	StockPriceResult getCurrentPrice(
		StockCode stockCode);

}
```

---

# 8. Adapter 구조

```text
adapter
└── out
    └── broker
        └── toss
            ├── TossAuthClient
            ├── TossAccountClient
            ├── TossOrderClient
            ├── TossMarketDataClient
            │
            ├── TossAuthAdapter
            ├── TossAccountAdapter
            ├── TossOrderAdapter
            └── TossMarketDataAdapter
```

---

# 9. 인증 처리 구조

```text
Application Service
        ↓
OrderPort
        ↓
TossOrderAdapter
        ↓
TossAccessTokenManager
        ↓
TossOrderClient
        ↓
Toss Open API
```

Application Service는

- OAuth
- AccessToken
- RestClient

를 알지 못한다.

---

# 10. TOMAS 권장 패키지 구조

```text
trading
└── adapter
    └── out
        └── broker
            └── toss
                ├── auth
                │
                ├── account
                │
                ├── order
                │
                ├── market
                │
                ├── dto
                │
                ├── exception
                │
                └── config
```

---

# 11. 장점

토스증권 Open API의 장점

- 표준 OAuth2 사용
- OpenAPI 기반
- 문서 품질 우수
- AI 친화적 구조
- 국내/미국 주식 통합
- 명확한 카테고리
- REST API 기반
- Java 적용 용이

---

# 12. 제약사항

현재 확인된 제약사항

- WebSocket 미지원
- Sandbox 환경 없음
- 실거래 환경 테스트 필요
- API 호출 제한 존재
- 토큰 만료 관리 필요

---

# 13. TOMAS 적용 전략

초기 구현은 다음 구조를 사용한다.

```text
Trading Application
        ↓
OrderPort
        ↓
TossOrderAdapter
        ↓
Toss Open API
```

향후

```text
OrderPort
 ↑
TossOrderAdapter

 ↑
KisOrderAdapter

 ↑
KiwoomOrderAdapter

 ↑
MockOrderAdapter
```

구조를 유지한다.

Application Service는 증권사 구현체를 알지 못한다.

---

# 14. 참고 자료

## 공식 문서

```text
https://developers.tossinvest.com/docs
```

## 토스증권

```text
https://corp.tossinvest.com/ko/open-api
```

---

# 15. 결론

토스증권 Open API는 TOMAS의 초기 증권사 Adapter로 채택하기에 충분한 수준의 API를 제공한다.

TOMAS는 Port와 Adapter 구조를 유지하며 토스증권 API를 Adapter Out에서 구현한다.

향후 KIS, 키움증권 등의 증권사 추가 시에도 Application Service 수정 없이 Adapter만 추가하는 방향으로 확장한다.