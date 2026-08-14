package kr.ai.tomas.trading.application.command;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderType;

class AmendStockOrderCommandTest {
	@Test
	void 지정가_주문의_가격과_수량을_정정한다() {
		final var command = command(OrderType.LIMIT, BigDecimal.TEN, BigDecimal.valueOf(70000));

		assertThat(command.quantity()).isEqualByComparingTo("10");
		assertThat(command.price()).isEqualByComparingTo("70000");
	}

	@Test
	void 변경값이_없으면_예외를_던진다() {
		assertInvalid(() -> command(OrderType.MARKET, null, null));
	}

	@Test
	void 주문유형과_가격이_맞지_않으면_예외를_던진다() {
		assertInvalid(() -> command(OrderType.LIMIT, BigDecimal.ONE, null));
		assertInvalid(() -> command(OrderType.MARKET, BigDecimal.ONE, BigDecimal.TEN));
	}

	private AmendStockOrderCommand command(
		final OrderType orderType,
		final BigDecimal quantity,
		final BigDecimal price
	) {
		return new AmendStockOrderCommand(Broker.TOSS, 1, "original-order", orderType, quantity, price);
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}
}
