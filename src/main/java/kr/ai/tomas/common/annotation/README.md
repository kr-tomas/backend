# Architecture Annotation

헥사고날 아키텍처에서 Spring Bean의 역할을 코드에 명확히 표시하는 스테레오타입 어노테이션입니다. 이벤트와 재시도처럼 특정 기능에 종속된 어노테이션은 이 패키지에 두지 않습니다.

## 구성요소

- `@UseCase`: 애플리케이션 UseCase 구현 서비스
- `@Adapter(type = IN)`: API 또는 이벤트 입력 Adapter
- `@Adapter(type = OUT)`: 외부 API, 저장소 같은 출력 Adapter
- `@Client`: 외부 시스템 통신 Client
- `@NonProductionProfile`: 운영에서 제공하지 않는 Bean의 비운영 환경 활성화 조건
- `AdapterType`: 입력·출력 Adapter 구분값

## 사용 예시

```java
@UseCase
public class FindBalanceService {
}

@Adapter(type = AdapterType.OUT)
public class BrokerBalanceAdapter {
}

@NonProductionProfile
@Adapter(type = AdapterType.IN)
public class DevelopmentApiController {
}
```

## 의존성 및 이동

- 필수 의존성: Spring Context
- `@Component`의 합성 어노테이션이므로 Component Scan 범위 안에 있어야 합니다.
- 비운영 프로필이 변경되면 각 사용처가 아니라 `@NonProductionProfile`의 허용 목록만 변경합니다.
- 운영 안전성을 위해 `!prod` 제외 조건 대신 활성화할 비운영 프로필을 명시합니다.
- 다른 프로젝트로 옮길 때 이 폴더 전체를 복사하고 기준 패키지만 변경합니다.
