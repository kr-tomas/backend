package kr.ai.tomas.trading.adapter.in.api.order;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.Broker;

class CancelStockOrderRequestTest {
	@Test
	void API_요청을_주문_취소_명령으로_변환한다() {
		final var request = new CancelStockOrderRequest("TOSS", 1, BigDecimal.ONE);

		final var command = request.toCommand("original-order");

		assertThat(command.broker()).isEqualTo(Broker.TOSS);
		assertThat(command.originalOrderId()).isEqualTo("original-order");
		assertThat(command.quantity()).isEqualByComparingTo("1");
	}
}
