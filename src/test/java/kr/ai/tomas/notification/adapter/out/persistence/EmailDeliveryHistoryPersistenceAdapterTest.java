package kr.ai.tomas.notification.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryEntity;
import kr.ai.tomas.notification.adapter.out.persistence.entity.EmailDeliveryHistoryId;
import kr.ai.tomas.notification.adapter.out.persistence.repository.EmailDeliveryHistoryJpaRepository;
import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.notification.domain.email.EmailDeliveryStatus;
import kr.ai.tomas.notification.domain.email.MaskedEmailAddress;
import kr.ai.tomas.notification.domain.email.exception.EmailException;

class EmailDeliveryHistoryPersistenceAdapterTest {
	private static final Logger log = LoggerFactory.getLogger(EmailDeliveryHistoryPersistenceAdapterTest.class);
	private static final ObjectId ORG_EVENT_ID = ObjectId.of("aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa");
	private static final MaskedEmailAddress RECIPIENT =
		new MaskedEmailAddress("cust****", "example.com");

	@Test
	void 준비중_이력을_실패_상태와_에러코드로_갱신한다() {
		final EmailDeliveryHistoryJpaRepository repository = mock(EmailDeliveryHistoryJpaRepository.class);
		final EmailDeliveryHistoryPersistenceAdapter adapter = new EmailDeliveryHistoryPersistenceAdapter(repository);
		final EmailDeliveryHistoryEntity preparing = preparing();
		when(repository.findById(historyId())).thenReturn(Optional.of(preparing));

		adapter.save(command(EmailDeliveryStatus.FAILED, "NOTI00004"));

		assertThat(preparing.getStatus()).isEqualTo(EmailDeliveryStatus.FAILED);
		assertThat(preparing.getErrorCode()).isEqualTo("NOTI00004");
		assertThat(preparing.getCompletedAt()).isNotNull();
		log.info("Email delivery status updated. status={}, errorCode={}",
			preparing.getStatus(), preparing.getErrorCode());
	}

	@Test
	void 준비중_이력을_성공_상태로_갱신한다() {
		final EmailDeliveryHistoryJpaRepository repository = mock(EmailDeliveryHistoryJpaRepository.class);
		final EmailDeliveryHistoryPersistenceAdapter adapter = new EmailDeliveryHistoryPersistenceAdapter(repository);
		final EmailDeliveryHistoryEntity preparing = preparing();
		when(repository.findById(historyId())).thenReturn(Optional.of(preparing));

		adapter.save(command(EmailDeliveryStatus.SUCCESS, null));

		assertThat(preparing.getStatus()).isEqualTo(EmailDeliveryStatus.SUCCESS);
		assertThat(preparing.getCompletedAt()).isNotNull();
		verify(repository).saveAndFlush(preparing);
	}

	@Test
	void 원거래_ID와_마스킹된_수신자를_하나의_이력으로_저장한다() {
		final EmailDeliveryHistoryJpaRepository repository = mock(EmailDeliveryHistoryJpaRepository.class);
		final EmailDeliveryHistoryPersistenceAdapter adapter = new EmailDeliveryHistoryPersistenceAdapter(repository);
		final RecordEmailDeliveryCommand command = command(EmailDeliveryStatus.PREPARING, null);

		adapter.save(command);

		final ArgumentCaptor<EmailDeliveryHistoryEntity> captor =
			ArgumentCaptor.forClass(EmailDeliveryHistoryEntity.class);
		verify(repository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getId()).isEqualTo(historyId());
		assertThat(captor.getValue().getStatus()).isEqualTo(EmailDeliveryStatus.PREPARING);
		assertThat(captor.getValue().getMaskedLocalPart()).isEqualTo("cust****");
		assertThat(captor.getValue().getEmailDomain()).isEqualTo("example.com");
	}

	@Test
	void DB_저장_실패를_이메일_예외로_변환한다() {
		final EmailDeliveryHistoryJpaRepository repository = mock(EmailDeliveryHistoryJpaRepository.class);
		final EmailDeliveryHistoryPersistenceAdapter adapter = new EmailDeliveryHistoryPersistenceAdapter(repository);
		when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("DB failure"));

		assertThatThrownBy(() -> adapter.save(command(EmailDeliveryStatus.FAILED, "NOTI00004")))
			.isInstanceOf(EmailException.class)
			.hasMessageContaining("발송 이력");
	}

	private EmailDeliveryHistoryEntity preparing() {
		return EmailDeliveryHistoryEntity.builder()
			.id(historyId())
			.status(EmailDeliveryStatus.PREPARING)
			.maskedLocalPart(RECIPIENT.localPart())
			.emailDomain(RECIPIENT.domain())
			.build();
	}

	private RecordEmailDeliveryCommand command(final EmailDeliveryStatus status, final String errorCode) {
		return RecordEmailDeliveryCommand.builder()
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260812")
			.transactionTime("01164619")
			.recipient(RECIPIENT)
			.status(status)
			.errorCode(errorCode)
			.completedAt(status == EmailDeliveryStatus.PREPARING
				? null : Instant.parse("2026-08-12T00:00:00Z"))
			.build();
	}

	private EmailDeliveryHistoryId historyId() {
		return EmailDeliveryHistoryId.builder()
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260812")
			.transactionTime("01164619")
			.build();
	}
}
