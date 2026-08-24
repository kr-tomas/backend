package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import kr.ai.tomas.account.adapter.out.persistence.entity.VirtualAccountEntity;

public interface VirtualAccountJpaRepository extends JpaRepository<VirtualAccountEntity, String> {
	List<VirtualAccountEntity> findByAccountAccountId(String brokerageAccountId);
}
