package kr.ai.tomas.agent.domain.type;

import kr.ai.tomas.common.persistence.ObjectIdCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** agent 모듈에서 발급하는 {@code ObjectId} 서비스 코드/카테고리 코드입니다. */
@Getter
@AllArgsConstructor
public enum AgentObjectIdCode implements ObjectIdCode {
	/** 세션 생성 (SeSsion CReate) */
	SESSION("AGNT", "SSCR"),
	/** 메시지 저장 (MeSsaGe save) */
	MESSAGE("AGNT", "MSSG");

	private final String serviceCode;
	private final String categoryCode;
}
