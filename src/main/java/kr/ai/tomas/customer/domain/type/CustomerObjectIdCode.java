package kr.ai.tomas.customer.domain.type;

import kr.ai.tomas.common.persistence.ObjectIdCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** customer 모듈에서 발급하는 {@code ObjectId} 서비스 코드/카테고리 코드입니다. */
@Getter
@AllArgsConstructor
public enum CustomerObjectIdCode implements ObjectIdCode {
	/** 고객 등록 (CusTomer ReGistration) */
	CUSTOMER("CUST", "CTRG");

	private final String serviceCode;
	private final String categoryCode;
}
