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

| 번호                                                                | 제목                        |    상태    | 버전 |
|-------------------------------------------------------------------|---------------------------|:--------:|:--:|
| [ADR-0001](0001-architecture-for-tomas.md)                        | 프로젝트의 모듈형 헥사고날 아키텍처를 채택한다 | Accepted | v1 |
| [ADR-0002](0002-module-communication-and-external-integration.md) | 모듈 간 통신 및 외부 시스템 연동 규칙    | Accepted | v1 |