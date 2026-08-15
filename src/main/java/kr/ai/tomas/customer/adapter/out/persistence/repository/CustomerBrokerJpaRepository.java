package kr.ai.tomas.customer.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerBrokerEntity;

public interface CustomerBrokerJpaRepository extends JpaRepository<CustomerBrokerEntity, String> {
}
