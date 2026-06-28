# ADR-9999: Architecture References

- 상태: Living Document
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

# 1. 목적

본 문서는 TOMAS 프로젝트의 아키텍처 설계 및 ADR 작성 시 참고한 문서와 기술 자료를 관리한다.

ADR-0001, ADR-0002, ADR-0003 및 이후 작성될 모든 Architecture Decision Record의 근거 자료를 기록한다.

본 문서는 지속적으로 추가되는 Living Document로 관리한다.

---

# 2. Spring Modulith

## 공식 문서

### Spring Modulith Reference

- URL

```text
https://docs.spring.io/spring-modulith/reference/index.html
```

- 작성 기관

Spring Team

- 참고 내용

- Application Module
- Named Interface
- ApplicationModule Type
- Event Publication
- Module Boundary
- Testing
- Documenter
- Runtime Observability

- 관련 ADR

```text
ADR-0001
ADR-0002
ADR-0003
```

---

## Spring Modulith를 사용해야 하는 이유와 장점

- URL

```text
https://medium.com/@ymh0302/spring-modulith-03dc4b7755be
```

- 작성자

ymh0302

- 참고 내용

- Spring Modulith 개념
- 모듈형 모놀리식
- MSA 이전 단계
- 모듈 경계 관리
- 이벤트 기반 구조

- 관련 ADR

```text
ADR-0001
```

---

## MSA로의 여정에서 만난 Spring Modulith 체리픽 해본 후기 🍒

- URL

```text
https://tech.kakaobank.com/posts/2507-legacy-to-modular-monolith-with-spring-modulith/
```

- 작성 기관

카카오뱅크

- 참고 내용

- ApplicationModules.verify()
- Named Interface
- Open Module
- Public API
- 모듈 의존성 관리
- 모듈 문서화
- 내부 구현 은닉
- Event 기반 처리
- ADR 관리

- 관련 ADR

```text
ADR-0001
ADR-0002
ADR-0003
```

---

## Spring Modulith 정리

- URL

```text
https://behoney.tistory.com/84
```

- 참고 내용

- Spring Modulith 소개
- Application Module
- Event
- Testing

- 관련 ADR

```text
ADR-0001
```

---

# 3. DDD / Hexagonal Architecture

## 우아한형제들 기술블로그

- URL

```text
https://techblog.woowahan.com/
```

- 작성 기관

우아한형제들

- 참고 내용

- DDD
- 의존성 역전(DIP)
- Persistence Ignorance
- Repository Pattern
- 계층 간 책임 분리
- 외부 시스템 추상화

- 관련 ADR

```text
ADR-0001
ADR-0003
```

---

## NAVER D2

- URL

```text
https://d2.naver.com/
```

- 작성 기관

NAVER

- 참고 내용

- Event Driven Architecture
- 시스템 경계
- 장애 전파 최소화
- 서비스 간 결합도 감소

- 관련 ADR

```text
ADR-0001
ADR-0003
```

---

## LINE Engineering

- URL

```text
https://engineering.linecorp.com/ko/blog
```

- 작성 기관

LINE

- 참고 내용

- Bounded Context
- Event Driven Architecture
- Service Isolation
- 장애 격리
- 도메인 경계

- 관련 ADR

```text
ADR-0001
ADR-0003
```

---

## Toss Tech

- URL

```text
https://toss.tech/
```

- 작성 기관

Toss

- 참고 내용

- 시스템 확장성
- 장애 격리
- 책임 분리
- 계층 분리
- 서비스 독립성

- 관련 ADR

```text
ADR-0001
ADR-0003
```

---

# 4. 관련 문서

```text
ADR-0001 : TOMAS 프로젝트의 모듈형 헥사고날 아키텍처를 채택한다.

ADR-0002 : 모듈 간 통신 및 외부 시스템 연동 규칙

ADR-0003 : Port를 경계(Boundary)로 사용하고 Adapter를 통해 외부 세계와 통신한다.

ADR-0004: Database와 Persistence를 외부 세계로 취급한다

ADR-0005: Event Driven Architecture와 Event Publisher 구조를 채택한다

ADR-0006: 공통 Infrastructure와 기술 설정의 책임을 분리한다
```

---

# 변경 이력

| Version | Date       | Description       |
|---------|------------|-------------------|
| v1      | 2026-06-24 | 최초 작성             |
| v1.1    | 2026-06-24 | ADR-0003 참고 자료 추가 |