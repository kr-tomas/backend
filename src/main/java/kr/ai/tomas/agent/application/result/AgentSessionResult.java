package kr.ai.tomas.agent.application.result;

import java.util.List;

import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

/** 에이전트 세션과 대화 이력입니다. */
@Builder
public record AgentSessionResult(ObjectId sessionId, List<AgentMessageResult> messages) {
}
