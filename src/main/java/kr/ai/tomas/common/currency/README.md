# Currency Formatting

프로젝트 전체의 통화 코드, 통화 기호 위치, 천 단위 구분, 손익 부호와 수익률 표현을 통일합니다.

## 구성요소

- `Currency`: 지원 통화 코드 (`KRW`, `USD`)
- `CurrencyAmountFormatter`: 금액, 손익, 수량, 수익률 표시
- `CurrencyStyle`: 통화 기호와 숫자 패턴 정의

## 사용 예시

```java
CurrencyAmountFormatter.formatWon(new BigDecimal("100000000"));
// 100,000,000 원

CurrencyAmountFormatter.formatDollarChange(new BigDecimal("14.31"));
// +$14.31
```

## 의존성 및 이동

- 외부 의존성: Lombok
- Spring Bean이 없는 순수 포맷 기능이므로 폴더를 복사해 바로 사용할 수 있습니다.
- 통화 추가 시 `Currency`와 `CURRENCY_STYLES`를 함께 확장합니다.
- 계산과 환율 조회는 이 패키지의 책임이 아닙니다.

