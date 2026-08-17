package kr.ai.tomas.agent.adapter.out.persistence;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import java.util.List;

import kr.ai.tomas.agent.adapter.out.persistence.entity.AgentMessageEntity;
import kr.ai.tomas.agent.adapter.out.persistence.entity.AgentSessionEntity;
import kr.ai.tomas.agent.adapter.out.persistence.repository.AgentMessageJpaRepository;
import kr.ai.tomas.agent.adapter.out.persistence.repository.AgentSessionJpaRepository;
import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.out.AgentPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.exception.AgentException;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class AgentPersistenceAdapter implements AgentPort {
	private static final String SERVICE_CODE = "AGNT";
	private static final String SESSION_CATEGORY_CODE = "SESS";

	private final ObjectIdGenerator objectIdGenerator;
	private final AgentSessionJpaRepository sessionRepository;
	private final AgentMessageJpaRepository messageRepository;

	@Override
	public ObjectId createSession() {
		final ObjectId sessionId = objectIdGenerator.generate(
			SERVICE_CODE, SESSION_CATEGORY_CODE, TimestampMode.VISIBLE);
		sessionRepository.save(AgentSessionEntity.builder()
			.sessionId(sessionId)
			.build());
		return sessionId;
	}

	@Override
	public AgentMessageResult saveMessage(final ManageAgentCommand.SaveMessage command) {
		requireSession(command.sessionId());
		final AgentMessageEntity saved = messageRepository.saveAndFlush(AgentMessageEntity.builder()
			.sessionId(command.sessionId())
			.role(command.role())
			.content(command.content())
			.provider(command.provider())
			.build());
		return toResult(saved);
	}

	@Override
	public List<AgentMessageResult> findMessages(final ObjectId sessionId) {
		requireSession(sessionId);
		return messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId.value()).stream()
			.map(this::toResult)
			.toList();
	}

	private AgentMessageResult toResult(final AgentMessageEntity entity) {
		return AgentMessageResult.builder()
			.role(entity.getRole())
			.content(entity.getContent())
			.provider(entity.getProvider())
			.createdAt(entity.getCreatedAt())
			.build();
	}

	private void requireSession(final ObjectId sessionId) {
		if (!sessionRepository.existsById(sessionId.value())) {
			throw new AgentException(SESSION_NOT_FOUND);
		}
	}
}
