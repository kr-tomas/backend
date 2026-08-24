package kr.ai.tomas.agent.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.FindAgentSessionUseCase;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.port.out.AgentPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.application.result.AgentSessionResult;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.RequiredArgsConstructor;

/** 에이전트 세션의 대화를 관리합니다. */
@UseCase
@RequiredArgsConstructor
@Transactional
public class AgentService implements ManageAgentUseCase, FindAgentSessionUseCase {
	private final AgentPort agentPort;
	private final LlmProviderRegistry llmProviderRegistry;

	@Override
	public ObjectId startSession() {
		return agentPort.createSession();
	}

	@Override
	public AgentMessageResult sendMessage(final ManageAgentCommand.SendMessage command) {
		final List<AgentMessageResult> history = agentPort.findMessages(command.sessionId());
		agentPort.saveMessage(ManageAgentCommand.SaveMessage.builder()
			.sessionId(command.sessionId())
			.role(MessageRole.USER)
			.content(command.content())
			.build());

		final String reply = llmProviderRegistry.resolve(command.provider())
			.generateReply(history, command.content());
		return agentPort.saveMessage(ManageAgentCommand.SaveMessage.builder()
			.sessionId(command.sessionId())
			.role(MessageRole.ASSISTANT)
			.content(reply)
			.provider(command.provider())
			.build());
	}

	@Override
	@Transactional(readOnly = true)
	public AgentSessionResult findSession(final ObjectId sessionId) {
		return AgentSessionResult.builder()
			.sessionId(sessionId)
			.messages(agentPort.findMessages(sessionId))
			.build();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectId> findSessions() {
		return agentPort.findSessions();
	}
}
