package kr.ai.tomas.agent.application.port.in;

import kr.ai.tomas.agent.application.result.AgentSessionResult;
import kr.ai.tomas.common.persistence.ObjectId;

/** 에이전트 세션의 대화 이력을 조회합니다. */
public interface FindAgentSessionUseCase {
	AgentSessionResult findSession(ObjectId sessionId);
}
