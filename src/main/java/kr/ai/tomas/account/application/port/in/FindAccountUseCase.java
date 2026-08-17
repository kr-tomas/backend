package kr.ai.tomas.account.application.port.in;

import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.persistence.ObjectId;

/** 실제 증권사 계좌의 등록 정보를 조회합니다. */
public interface FindAccountUseCase {
	AccountResult findAccount(ObjectId accountId);
}
