package kr.ai.tomas.customer.application.result;

import kr.ai.tomas.common.persistence.ObjectId;

/** 고객의 자동매매 LLM 선택 설정입니다. */
public record AutoTradingSettingResult(
	ObjectId customerId,
	String provider
) {
}
