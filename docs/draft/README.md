# Draft 문서

이 폴더는 구현 또는 운영 합의가 끝나지 않은 제안 문서를 관리한다. 현재 동작을 설명하는 확정 문서는 `docs/` 루트와 `docs/adr/`에 둔다.

## 사용 규칙

- 문서 첫 부분에 상태와 확정 조건을 명시한다.
- 현재 구현처럼 단정하지 않고 제안, 선택지, 확인 필요 사항을 구분한다.
- 결정이 확정되면 ADR 또는 정식 운영 문서로 이동하고 draft는 삭제한다.
- 비밀값, 실제 계좌번호, 개인정보는 예시에도 작성하지 않는다.

## 문서 목록

- [`operations-runbook.md`](operations-runbook.md): 운영 배포·점검·장애 대응 초안
- [`security-and-secrets.md`](security-and-secrets.md): 비밀정보와 암호화 키 운영 정책 초안
- [`release-checklist.md`](release-checklist.md): 릴리스 전후 확인 절차 초안
