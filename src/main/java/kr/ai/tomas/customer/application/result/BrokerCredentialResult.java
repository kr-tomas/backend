package kr.ai.tomas.customer.application.result;

import kr.ai.tomas.common.persistence.ObjectId;

/** 고객이 등록한 증권사 API 인증정보입니다. */
public record BrokerCredentialResult(
	ObjectId customerId,
	String brokerCode,
	String clientId,
	String clientSecret
) {
}
