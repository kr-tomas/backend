package kr.ai.tomas.notification.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryEntity;
import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryId;

/** 이메일 발송 이력 JPA Repository입니다. */
public interface EmailDeliveryHistoryJpaRepository
	extends JpaRepository<EmailDeliveryHistoryEntity, EmailDeliveryHistoryId> {
}
