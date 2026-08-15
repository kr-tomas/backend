package kr.ai.tomas.trading.domain.type;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

/** 증권사가 관리하는 주문 처리 상태입니다. */
public enum BrokerOrderStatus {
	PENDING,
	PENDING_CANCEL,
	PENDING_REPLACE,
	PARTIAL_FILLED,
	FILLED,
	CANCELED,
	REJECTED,
	CANCEL_REJECTED,
	REPLACE_REJECTED,
	REPLACED,
	@JsonEnumDefaultValue
	UNKNOWN;

	/** 현재 주문을 정정할 수 있는지 확인합니다. */
	public boolean canAmend() {
		return this == PENDING || this == PARTIAL_FILLED;
	}

	/** 현재 주문을 취소할 수 있는지 확인합니다. */
	public boolean canCancel() {
		return canAmend();
	}
}
