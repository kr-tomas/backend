package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountTransactionEntity;

public interface AccountTransactionJpaRepository extends JpaRepository<AccountTransactionEntity, String> {
	void deleteByAccountId(String accountId);
}
