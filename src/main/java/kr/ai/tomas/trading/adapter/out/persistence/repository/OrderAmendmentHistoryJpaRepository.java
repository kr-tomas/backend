package kr.ai.tomas.trading.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.domain.ClientOrderId;

/** 주문 정정 이력 JPA Repository입니다. */
public interface OrderAmendmentHistoryJpaRepository
	extends JpaRepository<OrderAmendmentHistoryEntity, ClientOrderId> {
}
