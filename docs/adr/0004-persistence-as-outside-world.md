# ADR-0004: Database와 Persistence를 외부 세계로 취급한다

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

# 1. 배경

TOMAS는 Database를 내부 시스템으로 간주하지 않는다.

Database 역시 외부 시스템이며, 구현 기술에 해당한다.

다음 기술들은 모두 변경 가능성이 존재한다.

- PostgreSQL
- MySQL
- Oracle
- DB2
- MongoDB
- Redis

Application과 Domain이 Repository나 Database에 직접 의존하게 되면 비즈니스 로직이 영속성 기술에 종속된다.

또한 테스트 환경에서 Database 없이 검증하기 어려워진다.

---

# 2. 결정

TOMAS는 Database를 외부 세계로 취급한다.

Persistence는 Adapter Out으로 관리한다.

Application Service는 Repository를 직접 참조하지 않고 Port를 통해 접근한다.

---

# 3. Database는 외부 시스템이다

```text
Application Service
        ↓
Persistence Port(Out)
        ↓
Persistence Adapter(Out)
        ↓
Repository
        ↓
Database
```

Database는 내부 세계가 아닌 Outside World에 속한다.

---

# 4. Application Service는 Repository를 직접 참조하지 않는다

잘못된 예

```java

@UseCase
public class BuyStockService {

	private final StockOrderJpaRepository repository;

}
```

올바른 구조

```java
public interface StockOrderPersistencePort {

	StockOrder save(StockOrder stockOrder);

}
```

```java

@UseCase
public class BuyStockService {

	private final StockOrderPersistencePort persistencePort;

}
```

---

# 5. Entity와 Domain은 분리한다

Domain

```java
public class StockOrder {
}
```

Persistence Entity

```java

@Entity
@Table(name = "TB_STOCK_ORDER")
public class StockOrderEntity {
}
```

JPA Annotation은 Domain에 존재하지 않는다.

---

# 6. 기대 효과

- Persistence 기술 변경 영향 최소화
- Mock 테스트 용이
- Database 독립성 확보
- Domain 보호
- DIP 적용

---

# 7. 핵심 원칙

```text
1. Database는 외부 세계이다.

2. Persistence는 Adapter Out이다.

3. Repository는 Application Service에서 직접 사용하지 않는다.

4. Domain과 Entity는 분리한다.

5. Application은 Persistence Port에만 의존한다.
```

# 8. Persistence 패키지 구조

TOMAS는 Database를 Outside World로 정의한다.

따라서 JPA, Repository, Entity와 같은 Persistence 기술은 모두 **Adapter Out**에 위치한다.

Persistence는 하나의 Adapter Out으로 관리하며, 다음과 같은 구조를 따른다.

```text
adapter
└── out
    └── persistence
        ├── adapter
        ├── entity
        ├── mapper
        └── repository
```

---

# 8.1 Entity

Entity는 Database와 매핑되는 객체이다.

Entity는 Domain 객체와 동일하지 않으며 Persistence 계층에만 존재한다.

```text
adapter
└── out
    └── persistence
        └── entity
            ├── StockOrderEntity
            ├── PortfolioEntity
            └── BrokerAccessTokenEntity
```

Entity는 다음 기술에 의존할 수 있다.

- JPA
- Hibernate
- Spring Data

반면 Domain은 Entity를 알지 못한다.

---

# 8.2 Repository

Repository는 Spring Data JPA Repository를 의미한다.

Repository는 Persistence Adapter 내부에서만 사용한다.

```text
adapter
└── out
    └── persistence
        └── repository
            ├── StockOrderJpaRepository
            ├── PortfolioJpaRepository
            └── BrokerAccessTokenJpaRepository
```

Application Service는 Repository를 직접 참조하지 않는다.

---

# 8.3 Mapper

Mapper는 Domain 객체와 Entity를 변환한다.

```text
adapter
└── out
    └── persistence
        └── mapper
            ├── StockOrderMapper
            ├── PortfolioMapper
            └── BrokerAccessTokenMapper
```

Mapper는 다음 변환을 담당한다.

```text
Domain
    ↓

Entity

Entity
    ↓

Domain
```

MapStruct 사용을 권장한다.

---

# 8.4 Persistence Adapter

Persistence Adapter는 Port Out의 구현체이다.

```text
adapter
└── out
    └── persistence
        └── adapter
            ├── StockOrderPersistenceAdapter
            ├── PortfolioPersistenceAdapter
            └── BrokerAccessTokenPersistenceAdapter
```

Persistence Adapter는 다음 역할을 수행한다.

- Port Out 구현
- Mapper 호출
- Repository 호출
- Database 접근

Application Service는 Persistence Adapter를 직접 참조하지 않는다.

---

# 8.5 Persistence 호출 흐름

Persistence는 다음 흐름으로 동작한다.

```text
Application Service
        ↓

StockOrderPersistencePort
        ↓

StockOrderPersistenceAdapter
        ↓

StockOrderMapper
        ↓

StockOrderJpaRepository
        ↓

Database
```

Application Service는 Database를 알지 못한다.

Database 접근은 Persistence Adapter를 통해서만 수행한다.

---

# 8.6 Domain과 Persistence 분리

Domain 객체와 Persistence 객체는 명확하게 분리한다.

```text
Domain
        │
        │
        ▼
StockOrder

        │
        ▼
Mapper

        │
        ▼
StockOrderEntity

        │
        ▼
JpaRepository

        │
        ▼
Database
```

Domain에는 다음 기술이 존재하지 않는다.

- JPA Annotation
- Repository
- Entity
- Hibernate
- Spring Data

Persistence는 Adapter Out 내부 구현으로 관리한다.

---

# 8.7 Persistence 설계 원칙

Persistence 계층은 다음 원칙을 따른다.

1. Entity는 `adapter.out.persistence.entity`에 위치한다.

2. Repository는 `adapter.out.persistence.repository`에 위치한다.

3. Mapper는 `adapter.out.persistence.mapper`에 위치한다.

4. Persistence Adapter는 `adapter.out.persistence.adapter`에 위치한다.

5. Application Service는 Repository를 직접 참조하지 않는다.

6. Repository는 Persistence Adapter 내부에서만 사용한다.

7. Domain은 Entity와 JPA를 알지 못한다.

8. Persistence는 Database와 통신하는 Adapter Out이다.

9. Mapper는 Domain과 Entity 간 변환만 담당한다.

10. Database는 항상 Port Out을 통해 접근한다.