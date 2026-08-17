package kr.ai.tomas.agent.application.result;

import java.time.Instant;

import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import lombok.Builder;

/** 에이전트 대화 메시지 한 건입니다. */
@Builder
public record AgentMessageResult(MessageRole role, String content, LlmProvider provider, Instant createdAt) {
}