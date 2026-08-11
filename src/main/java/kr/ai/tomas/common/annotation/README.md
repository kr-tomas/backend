# Architecture Annotation

헥사고날 아키텍처에서 Spring Bean의 역할을 코드에 명확히 표시하는 스테레오타입 어노테이션입니다. 이벤트와 재시도처럼 특정 기능에 종속된 어노테이션은 이 패키지에 두지 않습니다.

## 구성요소

- `@UseCase`: 애플리케이션 UseCase 구현 서비스
- `@Adapter(type = IN)`: API 또는 이벤트 입력 Adapter
- `@Adapter(type = OUT)`: 외부 API, 저장소 같은 출력 Adapter
- `@Client`: 외부 시스템 통신 Client
- `AdapterType`: 입력·출력 Adapter 구분값

## 사용 예시

```java
@UseCase
public class FindBalanceService {
}

@Adapter(type = AdapterType.OUT)
public class BrokerBalanceAdapter {
}
```

## 의존성 및 이동

- 필수 의존성: Spring Context
- `@Component`의 합성 어노테이션이므로 Component Scan 범위 안에 있어야 합니다.
- 다른 프로젝트로 옮길 때 이 폴더 전체를 복사하고 기준 패키지만 변경합니다.

