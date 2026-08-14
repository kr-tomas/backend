package kr.ai.tomas.trading.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.domain.ClientOrderId;

import java.util.Optional;

/** 주문 이력 JPA Repository입니다. */
public interface OrderHistoryJpaRepository extends JpaRepository<OrderHistoryEntity, ClientOrderId> {
	Optional<OrderHistoryEntity> findByBrokerOrderId(String brokerOrderId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select history from OrderHistoryEntity history where history.brokerOrderId = :brokerOrderId")
	Optional<OrderHistoryEntity> findByBrokerOrderIdForUpdate(@Param("brokerOrderId") String brokerOrderId);

	Optional<OrderHistoryEntity> findByOriginalBrokerOrderId(String originalBrokerOrderId);
}
