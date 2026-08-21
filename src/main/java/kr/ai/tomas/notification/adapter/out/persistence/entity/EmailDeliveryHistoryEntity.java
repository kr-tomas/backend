package kr.ai.tomas.notification.adapter.out.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import kr.ai.tomas.common.persistence.SearchableEncryptedStringConverter;
import kr.ai.tomas.notification.domain.email.EmailDeliveryStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** NOTI 스키마에 저장되는 이메일 발송 최종 이력입니다. */
@Getter
@Entity
@Table(name = "email_delivery_history", schema = "NOTI")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailDeliveryHistoryEntity extends AuditableEntity {
	@EmbeddedId
	private EmailDeliveryHistoryId id;
	@Enumerated(EnumType.STRING)
	@Column(name = "delivery_status", nullable = false, length = 10)
	private EmailDeliveryStatus status;
	@Column(name = "error_code", columnDefinition = "CHAR(9)")
	private String errorCode;
	@Column(name = "masked_local_part", nullable = false, length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String maskedLocalPart;
	@Column(name = "email_domain", nullable = false, length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String emailDomain;
	@Column(name = "completed_at")
	private Instant completedAt;

	@Builder
	public EmailDeliveryHistoryEntity(
		final EmailDeliveryHistoryId id,
		final EmailDeliveryStatus status,
		final String maskedLocalPart,
		final String emailDomain,
		final Instant completedAt
	) {
		this.id = id;
		this.status = status;
		this.maskedLocalPart = maskedLocalPart;
		this.emailDomain = emailDomain;
		this.completedAt = completedAt;
	}

	/** 준비 중 이력을 발송 성공 상태로 변경합니다. */
	public void markSuccess(final Instant completedAt) {
		this.status = EmailDeliveryStatus.SUCCESS;
		this.errorCode = null;
		this.completedAt = completedAt;
	}

	/** 준비 중 이력을 발송 실패 상태로 변경합니다. */
	public void markFailure(final String errorCode, final Instant completedAt) {
		this.status = EmailDeliveryStatus.FAILED;
		this.errorCode = errorCode;
		this.completedAt = completedAt;
	}
}
