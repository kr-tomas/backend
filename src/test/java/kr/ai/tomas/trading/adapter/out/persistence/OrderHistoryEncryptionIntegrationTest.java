package kr.ai.tomas.trading.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

@Transactional
@SpringBootTest
class OrderHistoryEncryptionIntegrationTest {
	private static final String ACCOUNT_NUMBER = "12345678901234567890";
	private static final String BROKER_ORDER_ID = "toss-order-id";

	@Autowired
	OrderHistoryJpaRepository repository;
	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	EntityManager entityManager;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM TRAD.order_cancellation_history");
		jdbcTemplate.update("DELETE FROM TRAD.order_amendment_history");
		jdbcTemplate.update("DELETE FROM TRAD.order_history");
	}

	@Test
	void 주문_개인정보를_암호화하고_주문_ID로_조회하면_복호화한다() {
		final OrderHistoryEntity order = OrderHistoryEntity.builder()
			.clientOrderId(new ClientOrderId("TOSS202608150000000000000000000001"))
			.originalEventId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
			.transactionDate("20260815")
			.transactionTime("12000000")
			.broker("TOSS")
			.accountNumber(ACCOUNT_NUMBER)
			.market("KOSPI")
			.symbol(new Symbol("005930"))
			.side(OrderSide.BUY)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(70_000))
			.currency(Currency.KRW)
			.build();
		order.markSuccess(BROKER_ORDER_ID, Instant.parse("2026-08-15T03:00:00Z"));
		repository.saveAndFlush(order);

		final var stored = jdbcTemplate.queryForMap("SELECT account_number, broker_order_id "
			+ "FROM TRAD.order_history WHERE client_order_id = ?", order.getClientOrderId().value());
		assertThat(stored.get("ACCOUNT_NUMBER")).asString().doesNotContain(ACCOUNT_NUMBER);
		assertThat(stored.get("BROKER_ORDER_ID")).asString().doesNotContain(BROKER_ORDER_ID);

		entityManager.clear();
		assertThat(repository.findByBrokerOrderId(BROKER_ORDER_ID))
			.get()
			.satisfies(found -> {
				assertThat(found.getAccountNumber()).isEqualTo(ACCOUNT_NUMBER);
				assertThat(found.getBrokerOrderId()).isEqualTo(BROKER_ORDER_ID);
			});
	}
}
