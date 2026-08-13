package kr.ai.tomas.trading.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;

/** 주문 이력 JPA Repository입니다. */
public interface OrderHistoryJpaRepository extends JpaRepository<OrderHistoryEntity, String> {
}
