package kr.ai.tomas.trading.application.command;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

class FindStockOrderCommandTest {
	@Test
	void 조회_시작일이_종료일보다_늦으면_예외를_던진다() {
		assertThatThrownBy(() -> new FindStockOrderCommand.Orders(Broker.TOSS, "12345678", 1,
			FindStockOrderCommand.OrderLifecycle.CLOSED, null, LocalDate.of(2026, 8, 15),
			LocalDate.of(2026, 8, 14), null, null, null, null, 20))
			.isInstanceOf(TradingException.class);
	}

	@Test
	void 주문번호가_없으면_상세_조회_예외를_던진다() {
		assertThatThrownBy(() -> new FindStockOrderCommand.Order(Broker.TOSS, "12345678", 1, " "))
			.isInstanceOf(TradingException.class);
	}
}
