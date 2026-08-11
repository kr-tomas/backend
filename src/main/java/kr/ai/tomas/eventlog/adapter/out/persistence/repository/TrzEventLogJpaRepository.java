package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogId;

public interface TrzEventLogJpaRepository extends JpaRepository<TrzEventLogEntity, TrzEventLogId> {
	@Query(value = """
		SELECT MAX(method_sequence_number)
		FROM trz_event_log
		WHERE trz_event_id = :#{#key.transactionEventId}
		  AND trz_tr_dt = :#{#key.transactionDate}
		  AND trz_tr_tm = :#{#key.transactionTime}
		  AND sequence_number = :#{#key.sequenceNumber}
		""", nativeQuery = true)
	Optional<String> findMaxMethodSequenceNumber(@Param("key") TrzEventLogLookupKey key);
}
