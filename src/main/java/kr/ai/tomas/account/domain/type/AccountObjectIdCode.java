package kr.ai.tomas.account.domain.type;

import kr.ai.tomas.common.persistence.ObjectIdCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** account 모듈에서 발급하는 {@code ObjectId} 서비스 코드/카테고리 코드입니다. */
@Getter
@AllArgsConstructor
public enum AccountObjectIdCode implements ObjectIdCode {
	/** 계좌 등록 (ACcount ReGistration) */
	BROKERAGE_ACCOUNT("ACCT", "ACRG"),
	/** 가상계좌 등록 (VirtuAl account ReGistration) */
	VIRTUAL_ACCOUNT("ACCT", "VARG");

	private final String serviceCode;
	private final String categoryCode;
}
