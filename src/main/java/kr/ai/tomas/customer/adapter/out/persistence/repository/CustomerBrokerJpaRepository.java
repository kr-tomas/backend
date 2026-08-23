package kr.ai.tomas.customer.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerBrokerEntity;
import kr.ai.tomas.customer.domain.CustomerBrokerId;

public interface CustomerBrokerJpaRepository extends JpaRepository<CustomerBrokerEntity, CustomerBrokerId> {
	Optional<CustomerBrokerEntity> findFirstByIdBrokerOrderByUpdatedAtDesc(String broker);
}
