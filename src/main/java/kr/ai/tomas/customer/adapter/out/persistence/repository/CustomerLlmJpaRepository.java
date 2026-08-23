package kr.ai.tomas.customer.adapter.out.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerLlmEntity;

public interface CustomerLlmJpaRepository extends JpaRepository<CustomerLlmEntity, UUID> {
	Optional<CustomerLlmEntity> findByCustomerCustomerIdAndProvider(String customerId, String provider);

	Optional<CustomerLlmEntity> findFirstByProviderOrderByUpdatedAtDesc(String provider);
}
