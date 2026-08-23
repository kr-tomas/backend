package kr.ai.tomas.customer.event;

import kr.ai.tomas.common.persistence.ObjectId;

/** 고객이 증권사 인증정보를 등록하거나 교체한 이벤트입니다. */
public record BrokerCredentialRegisteredEvent(ObjectId customerId, String brokerCode) {
}
