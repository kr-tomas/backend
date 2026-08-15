package kr.ai.tomas.trading.application.command;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

class CancelStockOrderCommandTest {
	@Test
	void 잔여수량_전체를_취소한다() {
		final var command = command(null);

		assertThat(command.quantity()).isNull();
	}

	@Test
	void 일부_수량만_취소한다() {
		final var command = command(BigDecimal.ONE);

		assertThat(command.quantity()).isEqualByComparingTo("1");
	}

	@Test
	void 계좌나_원주문_정보가_없으면_예외를_던진다() {
		assertInvalid(() -> new CancelStockOrderCommand(null, 1, "original-order", null));
		assertInvalid(() -> new CancelStockOrderCommand(Broker.TOSS, 0, "original-order", null));
		assertInvalid(() -> new CancelStockOrderCommand(Broker.TOSS, 1, " ", null));
	}

	@Test
	void 취소수량이_0_이하이면_예외를_던진다() {
		assertInvalid(() -> command(BigDecimal.ZERO));
	}

	private CancelStockOrderCommand command(final BigDecimal quantity) {
		return new CancelStockOrderCommand(Broker.TOSS, 1, "original-order", quantity);
	}

	private void assertInvalid(final org.assertj.core.api.ThrowableAssert.ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}
}
