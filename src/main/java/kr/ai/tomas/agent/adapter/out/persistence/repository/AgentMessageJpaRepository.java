package kr.ai.tomas.agent.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.agent.adapter.out.persistence.entity.AgentMessageEntity;

public interface AgentMessageJpaRepository extends JpaRepository<AgentMessageEntity, String> {
	List<AgentMessageEntity> findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
