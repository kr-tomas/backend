package kr.ai.tomas.trading.application.command;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

class PlaceStockOrderCommandTest {
	@Test
	void 지정가_주문을_생성한다() {
		assertThat(limitOrder().price()).isEqualByComparingTo("70000");
	}

	@Test
	void 시장가_주문에_가격을_지정하지_않으면_생성한다() {
		assertThat(command(StockMarket.NASDAQ, OrderType.MARKET, null, Currency.USD).price()).isNull();
	}

	@ParameterizedTest
	@EnumSource(value = OrderType.class)
	void 주문유형과_가격이_맞지_않으면_예외를_던진다(final OrderType orderType) {
		final BigDecimal price = orderType == OrderType.LIMIT ? null : BigDecimal.TEN;

		assertInvalid(() -> command(StockMarket.KOSPI, orderType, price, Currency.KRW));
	}

	@Test
	void 시장과_통화가_맞지_않으면_예외를_던진다() {
		assertInvalid(() -> command(StockMarket.KOSPI, OrderType.LIMIT, BigDecimal.TEN, Currency.USD));
	}

	@Test
	void 필수값이나_수량이_올바르지_않으면_예외를_던진다() {
		assertInvalid(() -> new PlaceStockOrderCommand(Broker.TOSS, " ", 0, null, null, null, null,
			BigDecimal.ZERO, null, null, null));
	}

	private PlaceStockOrderCommand limitOrder() {
		return command(StockMarket.KOSPI, OrderType.LIMIT, BigDecimal.valueOf(70000), Currency.KRW);
	}

	private PlaceStockOrderCommand command(
		final StockMarket market,
		final OrderType orderType,
		final BigDecimal price,
		final Currency currency
	) {
		return new PlaceStockOrderCommand(Broker.TOSS, "1234567890", 1, market, new Symbol("005930"),
			OrderSide.BUY, orderType, BigDecimal.ONE, price, currency, new ClientOrderId("order-001"));
	}

	private void assertInvalid(final ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}
}
