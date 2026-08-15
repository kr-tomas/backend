package kr.ai.tomas.trading.adapter.in.api.order;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderType;

class AmendStockOrderRequestTest {
	@Test
	void API_요청을_주문_정정_명령으로_변환한다() {
		final var request = new AmendStockOrderRequest(
			"TOSS", 1, OrderType.LIMIT, BigDecimal.ONE, BigDecimal.valueOf(70000));

		final var command = request.toCommand("original-order");

		assertThat(command.broker()).isEqualTo(Broker.TOSS);
		assertThat(command.originalOrderId()).isEqualTo("original-order");
	}
}
