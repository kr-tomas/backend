# 운영 Runbook 초안

> 상태: Draft  
> 확정 조건: 운영 인프라, 배포 주체, 백업 저장소, 모니터링 도구가 결정된 뒤 실제 명령과 담당자를 반영한다.

## 목적

TOMAS 운영 환경의 배포, 정상 여부 확인, 장애 대응, 복구 절차를 일관되게 수행하기 위한 초안이다.

## 현재 확인된 운영 전제

- 애플리케이션은 Java 21 실행 JAR 또는 Docker 이미지로 실행할 수 있다.
- `prod` 프로필은 PostgreSQL 연결과 `DATABASE_ENCRYPTION_KEY`를 필수로 요구한다.
- 실제 주문은 `BROKER_ORDER_ENABLED=true`일 때만 허용한다.
- Spring Shell과 REST Controller는 `local`, `dev`에서만 활성화된다.
- 이벤트는 인프로세스 Executor를 사용하므로 프로세스 종료 시 미처리 작업을 자동 복구하지 못한다.

## 배포 전 확인

- [ ] 배포 대상 commit SHA와 승인된 PR을 확인한다.
- [ ] `./gradlew --no-daemon test`가 성공했는지 확인한다.
- [ ] DB 스키마 변경과 Flyway 마이그레이션, Entity, DB 문서가 함께 반영됐는지 확인한다.
- [ ] 운영 DB 백업 또는 복구 지점을 확보한다.
- [ ] `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`를 Secret 저장소에서 주입한다.
- [ ] `DATABASE_ENCRYPTION_KEY`가 기존 데이터 암호화에 사용한 키와 같은지 확인한다.
- [ ] SMTP 설정과 외부 API 접근 네트워크를 확인한다.
- [ ] 자동매매와 실제 주문 활성화 값이 의도한 상태인지 확인한다.

## 기동 확인

```bash
java -Dspring.profiles.active=prod -jar tomas.jar
```

컨테이너 환경에서는 동일한 `prod` 프로필과 환경변수를 사용한다.

기동 후 다음을 확인한다.

- 애플리케이션이 DB 스키마 검증을 통과한다.
- Actuator health가 정상 상태다.
- 스케줄러 설정값이 예상 cron과 timezone으로 로드됐다.
- `EVLG` 이벤트 로그 저장 오류가 발생하지 않는다.
- 자동매매가 비활성화된 배포라면 스케줄러가 주문을 실행하지 않는다.

## 배포 후 점검

- [ ] 최근 이벤트 처리의 `EVLG.trz_method_log.execution_status`를 확인한다.
- [ ] `EVLG.error_trz_log` 신규 오류를 확인한다.
- [ ] 이메일 사용 시 `NOTI.email_delivery_history` 상태를 확인한다.
- [ ] 주문 사용 시 `TRAD.order_history`의 장시간 `READY` 상태를 확인한다.
- [ ] 외부 API 429, 5xx, timeout 증가 여부를 확인한다.

## 장애 대응

### 애플리케이션 기동 실패

1. 첫 번째 원인 예외와 Hibernate schema validation 오류를 확인한다.
2. DB 연결 정보와 `DATABASE_ENCRYPTION_KEY` 누락 여부를 확인한다.
3. 스키마 변경 누락이면 애플리케이션만 반복 재시작하지 말고 배포를 중단한다.
4. 직전 정상 버전과 DB 호환성을 확인한 뒤 롤백한다.

### 외부 API 장애

1. 증권사, LLM, 환율, 분석 API 중 실패 지점을 분리한다.
2. `EVLG.trz_method_log.retry_attempt`와 오류 상태 코드를 확인한다.
3. 조회 API는 프로젝트 재시도 정책에 맡기고 수동 반복 호출을 자제한다.
4. 주문 timeout·5xx는 결과가 불확실할 수 있으므로 재주문하지 않고 주문 조회로 실제 상태를 확인한다.

### 주문 이상

1. `BROKER_ORDER_ENABLED`와 실행 프로필을 확인한다.
2. `TRAD.order_history`의 `client_order_id`, `status`, `broker_order_id`, `error_code`를 확인한다.
3. `ORDER_RESULT_UNCERTAIN`은 동일 주문을 다시 보내지 않는다.
4. 증권사 주문 조회 결과와 내부 이력을 대조한다.
5. 원인 확인 전 자동매매를 비활성화한다.

### 이벤트 처리 지연

1. 실행 중인 프로세스와 비동기 Executor 종료 여부를 확인한다.
2. 장시간 실행 메서드는 `EVLG.trz_method_log.elapsed_ms`로 찾는다.
3. 프로세스 재시작 시 미처리 인메모리 이벤트가 복구되지 않음을 고려해 결과 저장소와 이력을 먼저 확인한다.

## 롤백

- 애플리케이션 롤백과 DB 롤백을 분리해 판단한다.
- DB 스키마가 이전 버전과 호환되면 애플리케이션 이미지만 직전 SHA로 되돌린다.
- 파괴적 DB 변경은 자동 롤백을 가정하지 않고 백업 복구 절차를 사용한다.
- 암호화 키는 롤백 대상이 아니다. 기존 데이터를 해독할 수 있는 키를 유지한다.

## 종료 전 확인 필요

- 실제 배포 플랫폼과 명령
- Actuator 접근 경로와 인증 방식
- 로그 수집·알림 도구
- PostgreSQL 백업 주기와 복구 목표
- 운영 담당자와 장애 연락 체계
