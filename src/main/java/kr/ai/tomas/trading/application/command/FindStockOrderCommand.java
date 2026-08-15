package kr.ai.tomas.trading.application.command;

import java.time.LocalDate;

import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.StockMarket;
import lombok.Builder;

/** 주식 주문 목록과 상세 조회 명령 모음입니다. */
public final class FindStockOrderCommand {
	private FindStockOrderCommand() {
	}

	@Builder
	public record Orders(
		Broker broker,
		String accountNumber,
		int accountSequence,
		OrderLifecycle status,
		Symbol symbol,
		LocalDate from,
		LocalDate to,
		StockMarket market,
		OrderSide side,
		BrokerOrderStatus orderStatus,
		String cursor,
		int limit
	) {
		public Orders {
			if (hasInvalidRequest(accountNumber, accountSequence, status, limit) || hasInvalidPeriod(from, to)) {
				throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
			}
		}
	}

	@Builder
	public record Order(Broker broker, String accountNumber, int accountSequence, String brokerOrderId) {
		public Order {
			if (accountNumber == null || accountNumber.isBlank() || accountSequence < 1
				|| brokerOrderId == null || brokerOrderId.isBlank()) {
				throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
			}
		}
	}

	public enum OrderLifecycle {
		OPEN,
		CLOSED
	}

	private static boolean hasInvalidPeriod(final LocalDate from, final LocalDate to) {
		return from != null && to != null && from.isAfter(to);
	}

	private static boolean hasInvalidRequest(
		final String accountNumber,
		final int accountSequence,
		final OrderLifecycle status,
		final int limit
	) {
		return accountNumber == null || accountNumber.isBlank() || accountSequence < 1
			|| status == null || limit < 1 || limit > 100;
	}
}
