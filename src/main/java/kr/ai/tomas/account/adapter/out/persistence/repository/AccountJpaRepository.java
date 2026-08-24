package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {
	Optional<AccountEntity> findByCustomerIdAndBrokerAndAccountNumber(
		String customerId, String broker, String accountNumber);

	Optional<AccountEntity> findByAccountIdAndCustomerId(String accountId, String customerId);

	List<AccountEntity> findByCustomerIdOrderByCreatedAtAsc(String customerId);

	long countByCustomerId(String customerId);
}
