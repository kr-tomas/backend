package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import kr.ai.tomas.account.adapter.out.persistence.entity.VirtualAccountEntity;

public interface VirtualAccountJpaRepository extends JpaRepository<VirtualAccountEntity, String> {
	Optional<VirtualAccountEntity> findByAccountIdAndAccountCustomerId(String accountId, String customerId);
}
