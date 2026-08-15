package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;

/** 주문 정정 전에 확인한 증권사 원주문 정보입니다. */
public record BrokerOrderDetails(
	BrokerOrderStatus status,
	BigDecimal quantity,
	BigDecimal filledQuantity
) {
	public boolean canAmend(final BigDecimal amendedQuantity) {
		return isActionable() && hasAmendableQuantity(amendedQuantity);
	}

	public boolean canCancel(final BigDecimal cancelQuantity) {
		return isActionable() && hasAmendableQuantity(cancelQuantity);
	}

	private boolean isActionable() {
		return status != null && status.canAmend() && quantity != null && filledQuantity != null;
	}

	private boolean hasAmendableQuantity(final BigDecimal amendedQuantity) {
		final BigDecimal remainingQuantity = quantity.subtract(filledQuantity);
		return remainingQuantity.signum() > 0
			&& (amendedQuantity == null || amendedQuantity.compareTo(remainingQuantity) <= 0);
	}
}
