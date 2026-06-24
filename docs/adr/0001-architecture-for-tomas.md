# ADR-0001: 프로젝트의 모듈형 헥사고날 아키텍처를 채택한다

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

## 1. 배경

TOMAS는 AI 기반 주식 매매 프로그램이다.

시스템은 다음 기능을 제공한다.

- 증권사 API를 통한 주식 매수 및 매도
- 계좌, 주문, 체결, 보유 종목 관리
- AI 기반 시장 분석 및 종목 분석
- AI 기반 매수, 매도, 관망 의견 생성
- 매매 결과 리포트 생성
- 시장 리포트 및 보유 종목 리포트 생성
- Markdown 기반 문서 생성
- PDF 및 이미지 변환
- 생성된 리포트 저장 및 사용자 전송
- 주기적인 시장 분석 및 리포트 생성 배치 작업

초기에는 하나의 Spring Boot 애플리케이션으로 개발한다.

다만 향후 다음 변경 가능성이 높다.

- 증권사 API 추가
- AI 모델 변경
- 리포트 유형 증가
- 배치 기능 추가
- 알림 채널 확대
- 일부 기능의 독립 서비스 분리

따라서 단순 패키지 분리가 아니라, 모듈 간 경계를 명확히 하고 검증 가능한 구조가 필요하다.

---

## 2. 결정

TOMAS는 다음 구조를 채택한다.

- Spring Modulith 기반 모듈형 모놀리식 구조
- 각 비즈니스 모듈 내부에 헥사고날 아키텍처 적용
- 모듈 간 통신은 Public API 또는 Event 사용
- 외부 시스템 연동은 Application Port를 통해 추상화
- 내부 구현체 직접 참조 금지
- Spring Modulith 테스트로 모듈 경계 검증
- ADR을 통해 아키텍처 의사결정 기록

---

## 3. 최상위 모듈 구조

```text
kr.ai.tomas
├── trading
├── analysis
├── reporting
├── common
└── TomasApplication
```

각 하위 패키지는 Spring Modulith에서 하나의 논리적 모듈로 인식된다.

---

## 4. 모듈별 책임

## 4.1 Trading 모듈

Trading 모듈은 실제 주식 주문과 거래 상태를 관리한다.

주요 책임은 다음과 같다.

- 매수 주문
- 매도 주문
- 주문 취소
- 주문 상태 관리
- 체결 상태 관리
- 계좌 잔고 조회
- 보유 종목 조회
- 거래 이력 조회
- 증권사 API 연동

Trading 모듈은 AI 분석, 리포트 생성, PDF 변환을 직접 수행하지 않는다.

---

## 4.2 Analysis 모듈

Analysis 모듈은 시장 데이터와 AI를 활용하여 투자 판단을 생성한다.

주요 책임은 다음과 같다.

- 시장 데이터 수집
- 종목 시세 분석
- 기술적 지표 계산
- 뉴스 및 공시 분석
- AI 기반 시장 분석
- AI 기반 종목 분석
- 매수, 매도, 관망 의견 생성
- 투자 판단 근거 생성
- 투자 판단 신뢰도 생성

Analysis 모듈은 주문을 직접 실행하지 않는다.

---

## 4.3 Reporting 모듈

Reporting 모듈은 Trading 및 Analysis 결과를 사용자에게 전달할 문서로 변환한다.

주요 책임은 다음과 같다.

- 매매 결과 리포트 생성
- 시장 분석 리포트 생성
- 보유 종목 리포트 생성
- Markdown 문서 생성
- PDF 변환
- 이미지 변환
- 파일 저장
- 이메일, Discord 등 알림 전송

Reporting 모듈은 Trading 또는 Analysis의 내부 Entity를 직접 참조하지 않는다.

---

## 4.4 Common 모듈

Common 모듈은 여러 모듈에서 공통으로 사용하는 기술적 요소만 제공한다.

예시는 다음과 같다.

- 공통 Annotation
- 공통 Exception
- 공통 ErrorCode
- 공통 Logging
- 공통 Event 인터페이스
- 공통 Utility
- 공통 Configuration

Common 모듈에는 비즈니스 로직을 작성하지 않는다.

---

## 5. Spring Modulith 모듈 경계 원칙

Spring Modulith에서는 최상위 패키지 기준으로 모듈을 인식한다.

TOMAS에서는 다음 패키지가 각각 하나의 모듈이다.

```text
kr.ai.tomas.trading
kr.ai.tomas.analysis
kr.ai.tomas.reporting
kr.ai.tomas.common
```

각 모듈은 내부 구현을 숨기고, 외부에는 명시적으로 공개한 API만 노출한다.

---

## 6. Public API 원칙

모듈 외부에서 접근 가능한 클래스는 제한한다.

공개 대상은 다음으로 제한한다.

```text
application.port.in
application.result
application.command
event
```

외부에서 직접 접근하면 안 되는 대상은 다음과 같다.

```text
domain
application.service
application.port.out
adapter
client
config
persistence
entity
repository
mapper
```

즉, 다른 모듈은 내부 Service, Entity, Repository, Client를 직접 참조하지 않는다.

---

## 7. 모듈 의존성 규칙

기본 의존성은 다음과 같다.

```text
trading   → common
analysis  → common
reporting → common
```

후속 처리는 이벤트 기반으로 처리한다.

```text
trading → event → reporting
analysis → event → reporting
```

직접 의존은 최소화한다.

금지 의존성은 다음과 같다.

```text
trading → analysis.application.service
trading → reporting.application.service
analysis → trading.application.service
reporting → trading.domain
reporting → analysis.domain
common → trading
common → analysis
common → reporting
```

---

## 8. Common 모듈 공개 정책

Common 모듈은 여러 모듈이 사용하는 기술 기반 모듈이다.

따라서 필요하다면 Spring Modulith의 OPEN 모듈로 관리할 수 있다.

```java
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package kr.ai.tomas.common;

import org.springframework.modulith.ApplicationModule;
```

단, OPEN으로 지정하더라도 Common에는 비즈니스 로직을 넣지 않는다.

---

## 9. 모듈 경계 검증

모듈 경계는 테스트로 검증한다.

```java
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class TomasModulithTests {

	@Test
	void verifyModularity() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		modules.verify();
	}
}
```

이 테스트는 다음 상황을 방지한다.

- Trading이 Analysis 내부 구현체 직접 참조
- Reporting이 Trading Entity 직접 참조
- Application Service가 다른 모듈의 Service 직접 참조
- Adapter가 잘못된 모듈의 Port 참조
- Common이 비즈니스 모듈에 의존

---

## 10. 문서화

Spring Modulith 문서화를 통해 현재 모듈 구조를 시각화한다.

```java
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class TomasDocumentationTests {

	@Test
	void createDocumentation() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);

		new Documenter(modules)
			.writeDocumentation();
	}
}
```

생성된 문서는 모듈 간 의존성 검토와 ADR 보완에 사용한다.

---

## 11. 헥사고날 아키텍처 적용

각 모듈 내부는 다음 흐름을 따른다.

```text
adapter.in
    ↓
application.port.in
    ↓
application.service
    ↓
domain
    ↓
application.port.out
    ↑
adapter.out
```

Application Service는 UseCase 흐름을 제어한다.

외부 API, DB, 파일, 알림 구현체는 직접 참조하지 않는다.

## 11.1 헥사고날 아키텍처를 선택한 이유

TOMAS는 단순한 CRUD 시스템이 아니다.

하나의 비즈니스 흐름 안에서도 다음과 같이 서로 성격이 다른 작업들이 존재한다.

- AI 분석
- 주식 매매
- 주문 내역 저장
- 리포트 생성
- PDF 변환
- 이미지 변환
- 파일 저장
- 알림 전송

각 작업은 서로 다른 외부 시스템에 의존하며, 실패 가능성과 중요도가 서로 다르다.

따라서 하나의 거대한 트랜잭션으로 처리하기보다, 각 유스케이스와 도메인의 트랜잭션 경계를 명확히 분리할 필요가 있다.

TOMAS는 이를 위해 모듈형 헥사고날 아키텍처를 채택한다.

---

### AI 분석과 주식 매매의 트랜잭션 분리

예를 들어 다음과 같은 흐름이 있다고 가정한다.

```text
AI 분석
↓
주식 매매
```

AI가 시장 분석 리포트를 생성한 이후 알 수 없는 이유로 증권사 API 호출이 실패할 수 있다.

만약 두 작업이 하나의 트랜잭션으로 묶여 있다면 다음 문제가 발생한다.

```text
AI 분석 성공
↓
주식 매매 실패
↓
전체 롤백
↓
AI 분석부터 다시 수행
```

AI 분석은 비용이 발생할 수 있으며, 동일한 요청을 다시 수행한다고 해서 항상 동일한 결과가 나온다는 보장도 없다.

또한 AI 분석은 주식 주문과는 다른 책임을 가진다.

따라서 다음과 같이 각각 독립된 유스케이스와 트랜잭션으로 관리한다.

```text
Analysis Domain
(트랜잭션 A)

AI 분석 수행
↓
분석 결과 생성 및 저장
↓
Commit

-----------------

Trading Domain
(트랜잭션 B)

분석 결과 기반 주문 수행
↓
주문 결과 저장
↓
Commit
```

주문이 실패하더라도 Analysis Domain의 결과는 유지된다.

재시도 시에는 분석 결과를 재활용하거나, 필요할 경우에만 다시 AI 분석을 수행할 수 있다.

---

### 주식 매매와 리포트 생성의 트랜잭션 분리

또 다른 예시는 다음과 같다.

```text
주식 매매
↓
매매 리포트 생성
↓
PDF 변환
↓
알림 전송
```

실제 주식 주문은 이미 증권사에서 체결되었는데, 이후 PDF 생성 과정에서 예외가 발생할 수 있다.

만약 모든 작업을 하나의 트랜잭션으로 처리한다면 다음 문제가 발생한다.

```text
주식 주문 성공
↓
PDF 생성 실패
↓
전체 롤백 시도
```

그러나 이미 외부 증권사에서는 주문이 체결되었기 때문에, 애플리케이션에서 롤백을 수행하더라도 실제 주식 거래를 취소할 수는 없다.

즉, 다음과 같은 상태 불일치가 발생할 수 있다.

```text
증권사 : 주문 완료

TOMAS :
롤백 발생
주문 정보 없음
```

이를 방지하기 위해 주문과 후속 작업의 트랜잭션을 분리한다.

```text
Trading Domain
(트랜잭션 A)

주식 주문
↓
주문 결과 저장
↓
Commit

-----------------

StockOrderCompletedEvent 발행

-----------------

Reporting Domain
(트랜잭션 B)

리포트 생성
↓
PDF 생성
↓
파일 저장
↓
알림 전송
↓
Commit
```

리포트 생성이 실패하더라도 이미 완료된 주식 거래는 롤백되지 않는다.

실패한 리포트 생성은 이벤트 재처리나 별도의 재시도를 통해 복구할 수 있다.

---

### 트랜잭션 경계와 책임 분리

TOMAS는 다음 원칙을 따른다.

```text
하나의 유스케이스는 하나의 트랜잭션을 가진다.

도메인 간에는 트랜잭션을 공유하지 않는다.

후속 작업은 Event를 통해 분리한다.

외부 시스템의 성공 여부를 하나의 거대한 트랜잭션으로 묶지 않는다.

실패 가능성이 높은 작업은 재처리가 가능하도록 설계한다.

이미 Commit된 비즈니스 상태는 다른 작업 실패 때문에 롤백하지 않는다.
```

이를 통해 다음 효과를 기대한다.

- 도메인별 책임 분리
- 트랜잭션 경계 명확화
- 장애 전파 최소화
- 재시도 및 복구 용이성 확보
- 외부 시스템과의 상태 불일치 최소화
- 이벤트 기반 확장 용이성 확보
- 향후 Kafka, RabbitMQ 등 메시지 시스템 도입 용이성 확보

따라서 TOMAS는 각 도메인과 유스케이스의 독립적인 트랜잭션 경계를 유지하기 위해 모듈형 헥사고날 아키텍처를 채택한다.

---

## 12. Trading 모듈 권장 구조

```text
trading
├── domain
│   ├── model
│   ├── service
│   └── event
│
├── application
│   ├── port
│   │   ├── in
│   │   └── out
│   ├── command
│   ├── result
│   └── service
│
├── adapter
│   ├── in
│   │   ├── scheduler
│   │   └── cli
│   │
│   └── out
│       ├── broker
│       │   └── toss
│       ├── persistence
│       └── event
│
└── config
```

---

## 13. 기대 효과

이 구조를 통해 다음 효과를 기대한다.

- 하나의 애플리케이션으로 빠르게 개발하고 배포할 수 있다.
- 모듈 간 경계를 테스트로 검증할 수 있다.
- 증권사 API 교체 및 추가가 쉬워진다.
- AI 모델 변경이 Trading 모듈에 직접 영향을 주지 않는다.
- 리포트 포맷 변경이 Trading 모듈에 영향을 주지 않는다.
- 향후 물리적 멀티모듈 또는 MSA로 분리하기 쉽다.
- 새로운 개발자가 ADR과 Modulith 문서를 통해 구조를 빠르게 이해할 수 있다.

---

## 14. 단점 및 고려사항

이 구조는 다음 비용을 가진다.

- Port, Adapter, Command, Result 클래스 수가 증가한다.
- 작은 기능도 계층을 고려해야 한다.
- 모듈 경계를 어기면 테스트가 실패하므로 초기 학습이 필요하다.
- Common 모듈이 비대해질 수 있으므로 관리가 필요하다.
- 이벤트 기반 처리에서는 멱등성과 재처리 정책이 필요하다.

---

## 15. 결론

TOMAS는 Spring Modulith 기반의 모듈형 모놀리식을 채택한다.

각 모듈 내부에는 헥사고날 아키텍처를 적용한다.

핵심 원칙은 다음과 같다.

```text
1. 모듈은 도메인 기준으로 나눈다.
2. 모듈 외부에는 Public API만 노출한다.
3. 내부 Service, Entity, Repository, Client 직접 참조를 금지한다.
4. 외부 시스템 연동은 Port와 Adapter로 분리한다.
5. 모듈 간 후속 처리는 Event로 처리한다.
6. Common은 기술 공통 모듈로만 사용한다.
7. 모듈 경계는 Spring Modulith 테스트로 검증한다.
8. 아키텍처 결정은 ADR로 기록한다.
```