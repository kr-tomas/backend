package kr.ai.tomas.account.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingEntity;
import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingId;

public interface AccountHoldingJpaRepository extends JpaRepository<AccountHoldingEntity, AccountHoldingId> {
	List<AccountHoldingEntity> findByIdAccountId(String accountId);

	void deleteByIdAccountId(String accountId);
}
