package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderType;
import lombok.Builder;

/** 주문 정정 이력 저장 명령 모음입니다. */
public final class RecordOrderAmendmentCommand {
	private RecordOrderAmendmentCommand() {
	}

	@Builder
	public record Prepare(
		ClientOrderId requestId,
		UUID originalEventId,
		String transactionDate,
		String transactionTime,
		String broker,
		int accountSequence,
		String originalOrderId,
		OrderType orderType,
		BigDecimal quantity,
		BigDecimal price
	) {
	}

	@Builder
	public record Complete(
		ClientOrderId requestId,
		OrderRequestStatus status,
		String amendedOrderId,
		String errorCode,
		Instant completedAt
	) {
	}
}
