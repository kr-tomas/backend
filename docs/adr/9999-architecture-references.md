# ADR-9999: Architecture References

- 상태: Living Document
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

# 1. 목적

본 문서는 TOMAS 프로젝트의 아키텍처 설계 및 ADR 작성 시 참고한 문서와 기술 자료를 관리한다.

ADR-0001, ADR-0002 및 이후 작성될 모든 Architecture Decision Record의 근거 자료를 기록한다.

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
- Testing
- Documenter
- Runtime Observability

- 관련 ADR

```text
ADR-0001
ADR-0002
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
- ADR 관리

- 관련 ADR

```text
ADR-0001
ADR-0002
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