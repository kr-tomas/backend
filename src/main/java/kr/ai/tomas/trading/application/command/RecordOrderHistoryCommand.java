package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;
import lombok.Builder;

/** 주문 이력 저장 명령 모음입니다. */
public final class RecordOrderHistoryCommand {
	private RecordOrderHistoryCommand() {
	}

	/**
	 * 주문 이력을 준비 상태로 최초 저장하기 위한 명령입니다.
	 *
	 */
	@Builder
	public record Prepare(
		ClientOrderId clientOrderId,
		ObjectId originalEventId,
		String transactionDate,
		String transactionTime,
		String broker,
		String accountNumber,
		StockMarket market,
		Symbol symbol,
		OrderSide side,
		OrderType orderType,
		BigDecimal quantity,
		BigDecimal price,
		Currency currency
	) {
	}

	/** 준비된 주문 이력을 성공 또는 실패 결과로 갱신하기 위한 명령입니다. */
	@Builder
	public record Complete(
		ClientOrderId clientOrderId,
		OrderRequestStatus status,
		String brokerOrderId,
		String errorCode,
		Instant completedAt
	) {
	}

	/** 기존 주문 행에 정정 요청을 준비 상태로 기록합니다. */
	@Builder
	public record PrepareAmendment(
		String originalBrokerOrderId,
		ObjectId originalEventId,
		String transactionDate,
		String transactionTime,
		int accountSequence,
		OrderType orderType,
		BigDecimal quantity,
		BigDecimal price
	) {
	}

	/** 준비된 정정 요청을 성공 또는 실패 결과로 갱신합니다. */
	@Builder
	public record CompleteAmendment(
		String originalBrokerOrderId,
		OrderRequestStatus status,
		String amendedBrokerOrderId,
		String errorCode,
		Instant completedAt
	) {
	}

	/** 기존 주문 행에 취소 요청을 준비 상태로 기록합니다. */
	@Builder
	public record PrepareCancellation(
		String originalBrokerOrderId,
		ObjectId originalEventId,
		String transactionDate,
		String transactionTime,
		int accountSequence,
		BigDecimal quantity
	) {
	}

	/** 준비된 취소 요청을 성공 또는 실패 결과로 갱신합니다. */
	@Builder
	public record CompleteCancellation(
		String originalBrokerOrderId,
		OrderRequestStatus status,
		String cancelledBrokerOrderId,
		String errorCode,
		Instant completedAt
	) {
	}
}
