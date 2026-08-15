package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

/** 증권사 주문 취소 Out Port 요청입니다. */
public record BrokerOrderCancellationCommand(
	int accountSequence,
	String originalOrderId,
	BigDecimal quantity
) {
}
