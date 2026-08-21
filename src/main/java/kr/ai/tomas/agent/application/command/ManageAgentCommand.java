package kr.ai.tomas.agent.application.command;

import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

public final class ManageAgentCommand {
	private ManageAgentCommand() {
	}

	/** 대상 세션에 사용자 질의를 전달하는 커맨드입니다. */
	@Builder
	public record SendMessage(ObjectId sessionId, String content, LlmProvider provider) {
	}

	/** 세션에 메시지 한 건을 저장하는 커맨드입니다. */
	@Builder
	public record SaveMessage(ObjectId sessionId, MessageRole role, String content, LlmProvider provider) {
	}
}