# Call Logging

개별 함수에 로깅 어노테이션을 추가하지 않고 Spring AOP로 Service와 Adapter의 호출 흐름을 기록합니다. 현재 `local` Profile에서만 활성화됩니다. 이벤트 송수신 로깅은 `eventlog` 헥사고날이 담당합니다.

## 구성요소

- `MethodCallLoggingConfig`, `MethodCallLoggingAspect`: Service와 Adapter의 매개변수, 반환값, 예외, 순서, 소요시간 기록
- `LogValueFormatter`: Record, 배열, 컬렉션과 Map의 안전한 표현 및 민감정보 마스킹
- `LogValueFormatterConfig`: 함수 호출 로그에서 사용하는 값 변환기 Bean

## 활성화

```shell
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

로거 레벨도 함께 설정해야 합니다.

```yaml
logging:
  level:
    kr.ai.tomas.common.logging.MethodCallLoggingAspect: DEBUG
```

## 로그 예시

```text
>>>>> METHOD CALL callId=00000001, sequence=01, depth=0, method=ReportService.create, arguments=[]
<<<<< METHOD RETURN callId=00000001, sequence=01, depth=0, method=ReportService.create, result=..., elapsedMs=12.3
```

## 안전 및 이동

- 비밀번호, 토큰, Secret, 인증정보와 전체 계좌번호는 `[MASKED]` 처리합니다.
- 문자열은 500자, 컬렉션은 10개, 객체 탐색은 3단계로 제한합니다.
- 임의 객체의 `toString()`은 호출하지 않습니다.
- 외부 의존성: Spring AOP, Spring Context, SLF4J, Lombok
- 다른 Common 기능에 대한 컴파일 의존성은 없습니다.
- 다른 프로젝트에서는 Pointcut의 기준 패키지와 활성화 Profile을 반드시 변경합니다.
