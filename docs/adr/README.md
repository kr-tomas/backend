# Architectural Decision Records

TOMAS 프로젝트의 주요 아키텍처 의사결정을 기록한다.

ADR(Architectural Decision Record)은 다음 내용을 남기기 위한 문서다.

- 어떤 문제를 해결하려 했는가
- 어떤 선택지를 검토했는가
- 왜 현재 방식을 선택했는가
- 선택에 따른 장점과 단점은 무엇인가
- 향후 변경 시 어떤 맥락을 고려해야 하는가

## 상태 정의

| 상태         | 설명                 |
|------------|--------------------|
| Proposed   | 제안 상태이며 아직 확정되지 않음 |
| Accepted   | 채택되어 프로젝트에 적용 중    |
| Deprecated | 더 이상 권장하지 않음       |
| Superseded | 다른 ADR에 의해 대체됨     |

## ADR 목록

| 번호                                                                | 제목                                                  |    상태    | 버전 |
|-------------------------------------------------------------------|-----------------------------------------------------|:--------:|:--:|
| [ADR-0001](0001-architecture-for-tomas.md)                        | 프로젝트의 모듈형 헥사고날 아키텍처를 채택한다                           | Accepted | v1 |
| [ADR-0002](0002-module-communication-and-external-integration.md) | 모듈 간 통신 및 외부 시스템 연동 규칙                              | Accepted | v1 |
| [ADR-0003](0003-port-and-adapter-boundary.md)                     | Port를 경계(Boundary)로 사용하고 Adapter를 통해 외부 세계와 통신한다    | Accepted | v1 |
| [ADR-0004](0004-persistence-as-outside-world.md)                  | Database와 Persistence를 외부 세계로 취급한다                  | Accepted | v1 |
| [ADR-0005](0005-event-driven-architecture.md)                     | Event Driven Architecture와 Event Publisher 구조를 채택한다 | Accepted | v1 |
| [ADR-0006](0006-shared-infrastructure-and-technology-boundary.md) | ADR-0006: 공통 Infrastructure와 기술 설정의 책임을 분리한다        | Accepted | v1 |
| [ADR-0007](0007-toss-exchange-rate-source-ownership.md)           | 토스증권 환율 소스는 trading 모듈에 자체 보유한다                     | Accepted | v1 |