package kr.ai.tomas.account.application.port.in;

import kr.ai.tomas.common.persistence.ObjectId;

/** 등록된 실제 증권사 계좌 수를 조회합니다. */
public interface CountAccountUseCase {
	long countBrokerageAccounts(ObjectId customerId);
}
