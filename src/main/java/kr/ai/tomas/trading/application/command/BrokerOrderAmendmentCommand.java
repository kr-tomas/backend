package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.type.OrderType;

/** 증권사 주문 정정 Out Port 요청입니다. */
public record BrokerOrderAmendmentCommand(
	int accountSequence,
	String originalOrderId,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price,
	ClientOrderId requestId
) {
}
