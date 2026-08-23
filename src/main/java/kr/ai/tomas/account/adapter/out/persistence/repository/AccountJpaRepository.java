package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {
	Optional<AccountEntity> findByBrokerAndAccountNumber(String broker, String accountNumber);
}
