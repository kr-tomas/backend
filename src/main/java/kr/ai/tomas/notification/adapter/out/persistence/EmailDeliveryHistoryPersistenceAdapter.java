package kr.ai.tomas.notification.adapter.out.persistence;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;

import org.springframework.dao.DataAccessException;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryEntity;
import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryId;
import kr.ai.tomas.notification.adapter.out.persistence.repository.EmailDeliveryHistoryJpaRepository;
import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.notification.application.port.out.EmailDeliveryHistoryPort;
import kr.ai.tomas.notification.domain.email.EmailDeliveryStatus;
import kr.ai.tomas.notification.domain.email.exception.EmailException;
import lombok.RequiredArgsConstructor;

/** 이메일 발송 이력과 수신자를 NOTI 스키마에 저장하는 Out Adapter입니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class EmailDeliveryHistoryPersistenceAdapter implements EmailDeliveryHistoryPort {
	private final EmailDeliveryHistoryJpaRepository historyRepository;

	@Override
	public void save(final RecordEmailDeliveryCommand command) {
		try {
			final EmailDeliveryHistoryId historyId = EmailDeliveryHistoryId.builder()
				.originalEventId(command.originalEventId())
				.transactionDate(command.transactionDate())
				.transactionTime(command.transactionTime())
				.build();
			final EmailDeliveryHistoryEntity history = historyRepository.findById(historyId)
				.map(entity -> changeStatus(entity, command))
				.orElseGet(() -> toHistoryEntity(historyId, command));
			historyRepository.saveAndFlush(history);
		} catch (final DataAccessException exception) {
			throw new EmailException(EMAIL_DELIVERY_HISTORY_STORAGE_FAILED, exception);
		}
	}

	/** 기존 발송 이력의 처리 상태를 갱신합니다. */
	private EmailDeliveryHistoryEntity changeStatus(
		final EmailDeliveryHistoryEntity entity,
		final RecordEmailDeliveryCommand command
	) {
		if (command.status() == EmailDeliveryStatus.SUCCESS) {
			entity.markSuccess(command.completedAt());
		} else if (command.status() == EmailDeliveryStatus.FAILED) {
			entity.markFailure(command.errorCode(), command.completedAt());
		}
		return entity;
	}

	/** 원거래에 대한 최초 발송 이력을 생성합니다. */
	private EmailDeliveryHistoryEntity toHistoryEntity(
		final EmailDeliveryHistoryId id,
		final RecordEmailDeliveryCommand command
	) {
		final EmailDeliveryHistoryEntity preparing = EmailDeliveryHistoryEntity.builder()
			.id(id)
			.status(EmailDeliveryStatus.PREPARING)
			.maskedLocalPart(command.recipient().localPart())
			.emailDomain(command.recipient().domain())
			.build();
		return changeStatus(preparing, command);
	}
}
