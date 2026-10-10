# 데이터베이스 마이그레이션

TOMAS의 데이터베이스 스키마는 Flyway 버전 마이그레이션으로 관리한다. 기준선은 `src/main/resources/db/migration/V1__baseline.sql`이며 Hibernate는 마이그레이션 이후 Entity와 스키마가 일치하는지 `validate`한다.

## 변경 규칙

- 적용된 마이그레이션 파일은 수정하거나 삭제하지 않는다.
- 스키마 변경은 다음 버전 파일을 추가하고 Entity, ERD, 테이블 명세, 테스트를 함께 수정한다.
- 파일명은 `V{순번}__{영문_설명}.sql` 형식을 사용한다.
- 실패한 변경은 기존 파일 수정 대신 후속 마이그레이션으로 복구한다.

## 신규 데이터베이스

빈 데이터베이스로 애플리케이션을 시작하면 Flyway가 V1부터 순서대로 적용하고 `flyway_schema_history`에 실행 결과를 기록한다. 마이그레이션에 실패하면 Hibernate 초기화 전에 기동이 중단된다.

## 기존 데이터베이스 전환

기존 `schema.sql`로 생성한 데이터베이스는 최초 전환 전에 백업하고 현재 V1 스키마와 일치하는지 확인한다. `baseline-on-migrate`는 기존 데이터베이스를 V1 기준선으로 등록하기 위한 전환 설정이다. TOMAS 업무 테이블이 별도 스키마에 있고 기본 스키마가 비어 있으면 멱등한 V1이 실행되며, 기존 테이블은 유지된다.

기존 스키마가 V1과 다르면 Hibernate `validate`가 기동을 차단한다. 이 경우 운영 데이터를 직접 수정하지 말고 차이를 보정하는 신규 마이그레이션을 먼저 작성한다.

## 확인

```bash
./gradlew test --tests 'kr.ai.tomas.infrastructure.database.DatabaseMigrationTest'
./gradlew --no-daemon test
```

`PostgreSqlPersistenceIntegrationTest`는 Docker가 있는 환경과 CI에서 PostgreSQL 17 컨테이너를 실행해 Flyway, Hibernate 검증, 핵심 타입·제약·암호화 영속성을 확인한다. Docker가 없는 로컬 환경에서는 해당 테스트만 건너뛴다.
