package kr.ai.tomas.trading.application.result;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;

class BrokerOrderDetailsTest {
	@Test
	void 미체결_잔여수량_이내면_정정할_수_있다() {
		final var order = new BrokerOrderDetails(
			BrokerOrderStatus.PARTIAL_FILLED, BigDecimal.TEN, BigDecimal.valueOf(3));

		assertThat(order.canAmend(BigDecimal.valueOf(7))).isTrue();
		assertThat(order.canAmend(null)).isTrue();
	}

	@Test
	void 완료된_주문이거나_잔여수량을_초과하면_정정할_수_없다() {
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.FILLED, BigDecimal.TEN, BigDecimal.TEN)
			.canAmend(BigDecimal.ONE)).isFalse();
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.PENDING, BigDecimal.TEN, BigDecimal.valueOf(3))
			.canAmend(BigDecimal.valueOf(8))).isFalse();
		assertThat(new BrokerOrderDetails(null, null, null).canAmend(BigDecimal.ONE)).isFalse();
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.UNKNOWN, BigDecimal.TEN, BigDecimal.ZERO)
			.canAmend(BigDecimal.ONE)).isFalse();
	}

	@Test
	void 미체결_잔여수량_이내면_취소할_수_있다() {
		final var order = new BrokerOrderDetails(
			BrokerOrderStatus.PARTIAL_FILLED, BigDecimal.TEN, BigDecimal.valueOf(3));

		assertThat(order.canCancel(BigDecimal.valueOf(7))).isTrue();
		assertThat(order.canCancel(null)).isTrue();
	}

	@Test
	void 완료된_주문이거나_잔여수량을_초과하면_취소할_수_없다() {
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.FILLED, BigDecimal.TEN, BigDecimal.TEN)
			.canCancel(null)).isFalse();
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.CANCELED, BigDecimal.TEN, BigDecimal.ZERO)
			.canCancel(null)).isFalse();
		assertThat(new BrokerOrderDetails(BrokerOrderStatus.PENDING, BigDecimal.TEN, BigDecimal.valueOf(3))
			.canCancel(BigDecimal.valueOf(8))).isFalse();
	}
}
