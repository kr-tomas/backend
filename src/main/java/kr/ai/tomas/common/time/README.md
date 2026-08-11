# Time

애플리케이션에서 현재 시각을 직접 조회하지 않고 주입 가능한 `Clock`을 사용하도록 Spring Bean을 제공합니다.

## 구성요소

- `ClockConfig`: 시스템 기본 타임존을 사용하는 `Clock` Bean

## 사용 예시

```java
@RequiredArgsConstructor
public class ReportService {
    private final Clock clock;

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
```

테스트에서는 고정 Clock을 주입하여 시스템 시각과 무관하게 결과를 검증합니다.

```java
Clock fixedClock = Clock.fixed(instant, ZoneId.of("Asia/Seoul"));
```

## 의존성 및 이동

- 외부 의존성: Spring Context
- 대상 시스템의 기준 시간대가 고정되어야 하면 `Clock.systemDefaultZone()`을 명시적인 `ZoneId`로 변경합니다.

