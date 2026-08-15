package kr.ai.tomas.trading.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderCancellationHistoryEntity;
import kr.ai.tomas.trading.domain.ClientOrderId;

/** 주문별 최근 취소 이력 JPA Repository입니다. */
public interface OrderCancellationHistoryJpaRepository
	extends JpaRepository<OrderCancellationHistoryEntity, ClientOrderId> {
	Optional<OrderCancellationHistoryEntity> findByOriginalBrokerOrderId(String originalBrokerOrderId);

	Optional<OrderCancellationHistoryEntity> findByCancelledBrokerOrderId(String cancelledBrokerOrderId);
}
