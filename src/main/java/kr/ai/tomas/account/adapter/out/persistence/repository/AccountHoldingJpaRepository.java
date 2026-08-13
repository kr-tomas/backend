package kr.ai.tomas.account.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountHoldingEntity;
import kr.ai.tomas.account.domain.type.Market;

public interface AccountHoldingJpaRepository extends JpaRepository<AccountHoldingEntity, String> {
	Optional<AccountHoldingEntity> findByAccountIdAndMarketAndSymbol(
		String accountId,
		Market market,
		String symbol
	);
}
