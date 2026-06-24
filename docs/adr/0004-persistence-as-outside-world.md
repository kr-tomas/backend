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
Persistence Port
        ↓
Persistence Adapter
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