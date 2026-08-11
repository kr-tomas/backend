package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.eventlog.adapter.out.persistence.entity.ErrorTrzLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzMethodLogId;

public interface ErrorTrzLogJpaRepository extends JpaRepository<ErrorTrzLogEntity, TrzMethodLogId> {
	boolean existsByIdTransactionEventIdAndIdTransactionDateAndIdTransactionTime(
		UUID transactionEventId,
		String transactionDate,
		String transactionTime
	);
}
