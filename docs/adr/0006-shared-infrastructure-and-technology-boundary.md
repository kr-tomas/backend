# ADR-0006: 공통 Infrastructure와 기술 설정의 책임을 분리한다

- 상태: Accepted
- 날짜: 2026-06-26
- 결정자: Sei Kim
- 버전: v1

---

# 1. 배경

TOMAS는 Spring Modulith 기반의 모듈형 모놀리식 구조를 채택한다.

각 도메인은 독립적인 비즈니스 책임을 가지며 Port와 Adapter를 통해 외부 시스템과 통신한다.

시스템은 다양한 외부 기술을 사용한다.

- Redis
- Kafka
- RabbitMQ
- WebClient
- ObjectMapper
- S3
- Email
- Discord
- Security
- Database

이러한 기술들은 여러 도메인에서 동시에 사용될 수 있다.

예를 들어 Redis는 다음과 같이 사용될 수 있다.

- Trading : Broker Access Token Cache
- Analysis : AI 분석 결과 Cache
- Reporting : 생성된 Report Cache

하지만 Redis 연결 설정은 모든 도메인에서 동일하다.

도메인마다 RedisConfig를 생성하면 중복이 발생하고,
반대로 Common 모듈에 모두 넣으면 Common이 거대한 기술 모듈(God Module)이 된다.

따라서 공통 기술 설정과 도메인별 구현 책임을 명확히 분리할 필요가 있다.

---

# 2. 결정

공통 기술(Infrastructure)은 별도의 Infrastructure 계층에서 관리한다.

도메인은 Infrastructure를 직접 사용하지 않는다.

도메인은 Port를 통해 기능을 요청하며,
Adapter Out이 Infrastructure를 이용하여 실제 외부 시스템과 통신한다.

---

# 3. Infrastructure의 역할

Infrastructure는 비즈니스 로직을 포함하지 않는다.

Infrastructure는 다음과 같은 공통 기술을 초기화하고 제공한다.

- Redis Connection
- Kafka Producer Factory
- WebClient Bean
- ObjectMapper
- S3 Client
- Security
- Cache Manager
- Scheduler 설정

Infrastructure는 기술 설정만 담당한다.

---

# 4. 권장 패키지 구조

```text
kr.ai.tomas

├── trading
├── analysis
├── reporting
├── common
│
└── infrastructure
    ├── redis
    ├── kafka
    ├── webclient
    ├── objectmapper
    ├── storage
    ├── security
    ├── cache
    └── scheduler
```

Infrastructure는 모든 모듈에서 사용할 수 있는 기술 Bean을 제공한다.

---

# 5. Domain의 책임

도메인은 Infrastructure를 직접 참조하지 않는다.

예를 들어 Trading에서 Redis를 사용한다고 해서

```java
RedisTemplate
```

를 직접 사용하지 않는다.

도메인은 다음 구조를 따른다.

```text
Application Service
        ↓
BrokerAccessTokenCachePort
        ↓
BrokerAccessTokenRedisAdapter
        ↓
RedisTemplate
        ↓
Redis
```

Application Service는 Port만 알고,
RedisTemplate은 Adapter 내부에서만 사용한다.

---

# 6. Infrastructure는 구현 기술을 캡슐화한다

Redis를 사용하는 예시는 다음과 같다.

```text
Infrastructure
    ↓
RedisConfig
    ↓
RedisConnectionFactory
    ↓
RedisTemplate
```

Trading Adapter는 해당 Bean만 주입받아 사용한다.

```java

@Component
public class BrokerAccessTokenRedisAdapter
	implements BrokerAccessTokenPersistencePort {

	private final RedisTemplate<String, Object> redisTemplate;

}
```

Application Service는 RedisTemplate을 알지 못한다.

---

# 7. Cache 구현은 도메인 책임이다

Redis는 공통 기술이다.

하지만 어떤 데이터를 Cache할 것인가는 도메인의 책임이다.

예를 들어 Trading은

```text
BrokerAccessTokenCache
```

를 가진다.

Analysis는

```text
AiAnalysisCache
```

를 가진다.

Reporting은

```text
ReportCache
```

를 가진다.

Cache의 의미는 도메인이 결정한다.

---

# 8. Infrastructure와 Adapter의 관계

Infrastructure는 기술 Bean을 제공한다.

Adapter는 해당 Bean을 이용하여 Port를 구현한다.

```text
Application Service
        ↓
Port Out
        ↓
Adapter Out
        ↓
Infrastructure Bean
        ↓
External System
```

즉,

Infrastructure는 Port를 구현하지 않는다.

Adapter가 Port를 구현한다.

---

# 9. Common과 Infrastructure의 차이

Common은 기술 공통 코드가 아니다.

Common은 횡단 관심사를 관리한다.

예를 들어

```text
common
├── annotation
├── exception
├── util
├── response
└── logging
```

Infrastructure는 외부 기술을 관리한다.

```text
infrastructure
├── redis
├── kafka
├── webclient
├── objectmapper
└── security
```

따라서 RedisConfig는 Common이 아니라 Infrastructure에 위치한다.

---

# 10. Infrastructure에 포함되는 대표 기술

Infrastructure에는 다음 기술들을 배치한다.

```text
Redis
Kafka
RabbitMQ
WebClient
RestClient
ObjectMapper
Jackson
S3
SMTP
Scheduler
Security
CacheManager
Clock
UUID Generator
```

공통 기술 Bean은 모두 Infrastructure에서 관리한다.

---

# 11. Infrastructure에 포함되지 않는 것

다음 요소들은 Infrastructure가 아니다.

```text
BrokerAccessTokenCache
AiAnalysisCache
StockOrderRepository
PortfolioRepository
TossAccountAdapter
DiscordNotificationAdapter
```

이들은 도메인별 Adapter이다.

---

# 12. 기대 효과

이 구조를 통해 다음 효과를 기대한다.

- 공통 기술 설정 중복 제거
- 도메인과 기술 구현 분리
- Redis, Kafka 등의 교체 용이
- Infrastructure 재사용
- Spring Configuration 집중 관리
- 도메인 책임 명확화
- Common 모듈 비대화 방지

---

# 13. 결론

TOMAS는 공통 기술을 Infrastructure 계층에서 관리한다.

Infrastructure는 기술 Bean만 제공하며 비즈니스 로직을 포함하지 않는다.

도메인은 Port를 통해 기능을 요청하고,
Adapter가 Infrastructure를 이용하여 외부 시스템과 통신한다.

Redis, Kafka, WebClient, Security 등의 기술은 모두 동일한 원칙을 따른다.

---

# 핵심 원칙

```text
1. Infrastructure는 공통 기술을 관리한다.

2. Infrastructure는 Port를 구현하지 않는다.

3. Adapter가 Port를 구현한다.

4. Adapter는 Infrastructure Bean을 사용한다.

5. Application Service는 Infrastructure를 직접 참조하지 않는다.

6. RedisTemplate, KafkaTemplate 등의 기술 객체는 Adapter 내부에서만 사용한다.

7. Common은 기술 설정이 아니라 횡단 관심사를 관리한다.

8. Cache의 의미는 도메인이 결정한다.

9. Redis, Kafka, WebClient 등은 모두 동일한 구조를 따른다.

10. 기술 변경은 Infrastructure와 Adapter에서만 발생해야 한다.
```