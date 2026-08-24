package kr.ai.tomas.agent.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.agent.adapter.out.persistence.entity.AgentSessionEntity;

public interface AgentSessionJpaRepository extends JpaRepository<AgentSessionEntity, String> {
	List<AgentSessionEntity> findAllByOrderByCreatedAtDesc();
}
