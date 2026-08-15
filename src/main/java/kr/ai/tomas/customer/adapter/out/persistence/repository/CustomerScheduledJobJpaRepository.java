package kr.ai.tomas.customer.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobEntity;
import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerScheduledJobId;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

public interface CustomerScheduledJobJpaRepository
	extends JpaRepository<CustomerScheduledJobEntity, CustomerScheduledJobId> {
	@Query("select subscription.customerId from CustomerScheduledJobEntity subscription "
		+ "where subscription.jobType = :jobType and subscription.enabled = true")
	List<String> findEnabledCustomerIds(@Param("jobType") ScheduledJobType jobType);
}
