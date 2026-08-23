package kr.ai.tomas.customer.application.result;

import kr.ai.tomas.common.persistence.ObjectId;

/** 고객이 등록한 LLM API 설정입니다. */
public record LlmSettingResult(
	ObjectId customerId,
	String provider,
	String apiKey,
	String model
) {
}
