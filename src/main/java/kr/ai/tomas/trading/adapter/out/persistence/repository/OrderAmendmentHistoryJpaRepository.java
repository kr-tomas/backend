package kr.ai.tomas.trading.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.domain.ClientOrderId;

/** 주문별 최근 정정 이력 JPA Repository입니다. */
public interface OrderAmendmentHistoryJpaRepository
	extends JpaRepository<OrderAmendmentHistoryEntity, ClientOrderId> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select amendment from OrderAmendmentHistoryEntity amendment "
		+ "where amendment.orderHistory.clientOrderId = :clientOrderId")
	Optional<OrderAmendmentHistoryEntity> findByClientOrderIdForUpdate(
		@Param("clientOrderId") ClientOrderId clientOrderId);

	Optional<OrderAmendmentHistoryEntity> findByOriginalBrokerOrderId(String originalBrokerOrderId);

	Optional<OrderAmendmentHistoryEntity> findByAmendedBrokerOrderId(String amendedBrokerOrderId);
}
