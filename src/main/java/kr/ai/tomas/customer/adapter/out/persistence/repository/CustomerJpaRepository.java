package kr.ai.tomas.customer.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import kr.ai.tomas.customer.adapter.out.persistence.entity.CustomerEntity;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, String> {
	List<CustomerEntity> findAllByOrderByCreatedAtAsc();

	Optional<CustomerEntity> findFirstByOrderByUpdatedAtDesc();

	@Query("select scheduledJob.customer from CustomerScheduledJobEntity scheduledJob "
		+ "where scheduledJob.id.jobType = :jobType and scheduledJob.enabled = true")
	List<CustomerEntity> findSubscribedCustomers(@Param("jobType") ScheduledJobType jobType);
}
