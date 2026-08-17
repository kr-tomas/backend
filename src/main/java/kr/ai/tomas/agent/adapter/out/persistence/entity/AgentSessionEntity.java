package kr.ai.tomas.agent.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 에이전트 대화 세션 Entity입니다. */
@Getter
@Entity
@Table(name = "agent_session", schema = "AGNT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AgentSessionEntity extends AuditableEntity {
	@Id
	@Column(name = "session_id", columnDefinition = "CHAR(36)")
	private String sessionId;

	@Builder
	private AgentSessionEntity(final ObjectId sessionId) {
		this.sessionId = sessionId.value();
	}
}
