# TOSS

토스증권 관련 기술 문서를 관리한다.

TOMAS 프로젝트에서 사용하는 토스증권 API의 구조, 인증 방식, 주문 API, 계좌 API 및 제약사항 등을 기록한다.

공식 문서를 Source of Truth로 사용한다.

# 문서 상태

| 상태          | 설명                     |
|-------------|------------------------|
| Planned     | 문서 작성 예정               |
| Draft       | 초안 작성 상태. 내용은 변경될 수 있음 |
| In Progress | 조사 및 작성 진행 중           |
| Review      | 검토 및 테스트 진행 중          |
| Accepted    | 검토 완료 및 공식 문서로 승인됨     |
| Updating    | 기존 문서를 수정 중            |
| Deprecated  | 더 이상 사용하지 않음           |

---

# 상태 흐름

```text
Planned
    ↓
Draft
    ↓
In Progress
    ↓
Review
    ↓
Accepted
```

문서 수정 시

```text
Accepted
    ↓
Updating
    ↓
Review
    ↓
Accepted
```

---

## 문서 관리 원칙

1. 모든 문서는 상태(Status)를 가진다.
2. 구현은 Accepted 상태 문서를 기준으로 진행한다.
3. Draft 문서는 변경 가능성을 가진다.
4. Deprecated 문서는 삭제하지 않는다.
5. 공식 문서를 Source of Truth로 사용한다.
6. TOMAS 구현 방식은 ADR 문서를 우선 따른다.

## TOSS 문서 목록

| 번호                                    | 제목               |  상태   | 버전 |
|---------------------------------------|------------------|:-----:|:--:|
| [TOSS-0001](TOSS0001-openapi-docs.md) | 토스증권 Open API 분석 | Draft | v1 |