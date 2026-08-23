# 릴리스 체크리스트 초안

> 상태: Draft  
> 확정 조건: 브랜치 전략과 배포 파이프라인이 확정되면 실제 CI/CD 단계에 맞게 수정한다.

## 변경 범위

- [ ] 관련 이슈와 PR이 연결돼 있다.
- [ ] 코드, 설정, 스키마, 테스트, 문서 변경이 같은 요구사항을 설명한다.
- [ ] 불필요한 디버그 코드, TODO, 임시 파일을 제거했다.
- [ ] 민감정보와 실제 계좌번호가 변경 내역에 없다.

## 아키텍처

- [ ] 모듈 외부 참조는 `application.port.in`, `application.command`, `application.result`, `event`로 제한된다.
- [ ] 기능 흐름은 `Port In → Application Service → Port Out → Adapter`를 유지한다.
- [ ] 이벤트는 `ReliableEventPublisher`를 사용한다.
- [ ] 외부 API 오류 변환과 재시도 정책이 기존 Executor·Aspect를 재사용한다.
- [ ] 주문 호출에 일반 조회 재시도 정책을 적용하지 않았다.

## 데이터베이스

- [ ] Entity 변경과 `src/main/resources/schema.sql`이 일치한다.
- [ ] `docs/database_schema.md`와 `docs/database_erd.md`를 갱신했다.
- [ ] enum 변경과 DB `CHECK` 제약이 일치한다.
- [ ] 암호화 Converter 적용 여부를 확인했다.
- [ ] 운영 데이터 마이그레이션과 롤백 가능성을 검토했다.

## 설정과 보안

- [ ] 운영 필수 환경변수 목록을 확인했다.
- [ ] `DATABASE_ENCRYPTION_KEY` 변경 여부와 기존 데이터 호환성을 확인했다.
- [ ] `BROKER_ORDER_ENABLED`와 자동매매 활성화 값이 의도한 상태다.
- [ ] 로그, 테스트 Fixture, PR 설명에 Secret이 없다.

## 검증

```bash
./gradlew --no-daemon test
```

- [ ] 전체 테스트가 성공했다.
- [ ] JaCoCo 라인 커버리지 100% 검증이 성공했다.
- [ ] Spring Modulith 경계 검증이 성공했다.
- [ ] 필요한 로컬 실행 또는 외부 연동 smoke test를 수행했다.
- [ ] Markdown 링크와 문서 예시가 현재 경로·명령과 일치한다.

## 배포

- [ ] 배포 commit SHA를 기록했다.
- [ ] DB 백업 또는 복구 지점을 확보했다.
- [ ] 배포 후 health와 주요 로그를 확인할 담당자가 있다.
- [ ] 주문 또는 자동매매 활성화 배포는 별도 승인했다.
- [ ] 롤백 버전과 롤백 조건을 정했다.

## 배포 후

- [ ] Actuator health를 확인했다.
- [ ] `EVLG.error_trz_log` 신규 오류를 확인했다.
- [ ] 이메일 사용 시 `NOTI.email_delivery_history`를 확인했다.
- [ ] 주문 사용 시 장시간 `READY` 또는 `ORDER_RESULT_UNCERTAIN`을 확인했다.
- [ ] 문제와 후속 작업을 이슈 또는 운영 기록에 남겼다.
