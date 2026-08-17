package kr.ai.tomas.agent.adapter.out.persistence.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 에이전트 대화 메시지 Entity입니다. */
@Getter
@Entity
@Table(name = "agent_message", schema = "AGNT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentMessageEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "message_id")
	private Long messageId;
	@Column(name = "session_id", nullable = false, columnDefinition = "CHAR(36)")
	private String sessionId;
	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false, length = 16)
	private MessageRole role;
	@Lob
	@Column(name = "content", nullable = false)
	private String content;
	@Enumerated(EnumType.STRING)
	@Column(name = "provider", length = 16)
	private LlmProvider provider;
	@CreationTimestamp(source = SourceType.DB)
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Builder
	private AgentMessageEntity(
		final ObjectId sessionId, final MessageRole role, final String content, final LlmProvider provider
	) {
		this.sessionId = sessionId.value();
		this.role = role;
		this.content = content;
		this.provider = provider;
	}
}
