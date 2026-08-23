package kr.ai.tomas.customer.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerAutoTradingEntity;

public interface CustomerAutoTradingJpaRepository extends JpaRepository<CustomerAutoTradingEntity, String> {
	Optional<CustomerAutoTradingEntity> findFirstByOrderByUpdatedAtDesc();
}
