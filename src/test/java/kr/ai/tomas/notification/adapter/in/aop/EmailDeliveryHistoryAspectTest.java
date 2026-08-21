package kr.ai.tomas.notification.adapter.in.aop;

import static kr.ai.tomas.notification.domain.email.exception.EmailErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.RecordEmailDeliveryUseCase;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailDeliveryStatus;
import kr.ai.tomas.notification.domain.email.EmailMessage;
import kr.ai.tomas.notification.domain.email.exception.EmailException;

class EmailDeliveryHistoryAspectTest {
	private static final Logger log = LoggerFactory.getLogger(EmailDeliveryHistoryAspectTest.class);
	private static final Instant NOW = Instant.parse("2026-08-12T00:00:00Z");
	private static final String ORG_EVENT_VALUE =
		"2026081201164619NOTIaaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa00";

	private RecordEmailDeliveryUseCase useCase;
	private EventTraceContext traceContext;
	private EmailDeliveryHistoryAspect aspect;

	@BeforeEach
	void setUp() {
		useCase = mock(RecordEmailDeliveryUseCase.class);
		traceContext = new EventTraceContext();
		traceContext.push(EventTrace.original(new EventId(ORG_EVENT_VALUE)));
		aspect = new EmailDeliveryHistoryAspect(useCase, traceContext, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	@AfterEach
	void tearDown() {
		traceContext.pop();
	}

	@Test
	void 발송_성공을_기록하고_이력_저장_장애는_격리한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint();
		final EmailDeliveryResult result = new EmailDeliveryResult(
			UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), NOW);
		when(joinPoint.proceed()).thenReturn(result);
		doThrow(new IllegalStateException("history failure")).when(useCase).record(any());

		final Object actual = aspect.historyRecord(joinPoint);

		final ArgumentCaptor<RecordEmailDeliveryCommand> captor =
			ArgumentCaptor.forClass(RecordEmailDeliveryCommand.class);
		verify(useCase, times(2)).record(captor.capture());
		assertThat(captor.getAllValues().getFirst().status()).isEqualTo(EmailDeliveryStatus.PREPARING);
		assertThat(captor.getAllValues().getFirst().completedAt()).isNull();
		final RecordEmailDeliveryCommand completed = captor.getAllValues().get(1);
		assertThat(actual).isEqualTo(result);
		assertThat(completed.originalEventId())
			.isEqualTo(ObjectId.of("aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa"));
		assertThat(completed.transactionDate()).isEqualTo("20260812");
		assertThat(completed.transactionTime()).isEqualTo("01164619");
		assertThat(completed.status()).isEqualTo(EmailDeliveryStatus.SUCCESS);
		assertThat(completed.errorCode()).isNull();
		assertThat(completed.completedAt()).isEqualTo(result.sentAt());
		assertThat(completed.recipient().localPart()).isEqualTo("cust****");
		log.info("Email success history verified. orgEventId={}", completed.originalEventId());
	}

	@Test
	void 프로젝트_예외의_에러코드로_발송_실패를_기록한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint();
		final EmailException failure = new EmailException(EMAIL_SEND_FAILED);
		when(joinPoint.proceed()).thenThrow(failure);

		assertThatThrownBy(() -> aspect.historyRecord(joinPoint)).isSameAs(failure);

		final ArgumentCaptor<RecordEmailDeliveryCommand> captor =
			ArgumentCaptor.forClass(RecordEmailDeliveryCommand.class);
		verify(useCase, times(2)).record(captor.capture());
		assertThat(captor.getAllValues()).extracting(RecordEmailDeliveryCommand::status)
			.containsExactly(EmailDeliveryStatus.PREPARING, EmailDeliveryStatus.FAILED);
		final RecordEmailDeliveryCommand failed = captor.getAllValues().get(1);
		assertThat(failed.errorCode()).isEqualTo("NOTI00004");
		assertThat(failed.completedAt()).isEqualTo(NOW);
		log.info("Email failure history verified. errorCode={}", failed.errorCode());
	}

	@Test
	void 알_수_없는_예외는_공통_시스템_에러코드로_기록한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint();
		final IllegalStateException root = new IllegalStateException("unknown");
		final RuntimeException failure = new RuntimeException("wrapped", root);
		when(joinPoint.proceed()).thenThrow(failure);

		assertThatThrownBy(() -> aspect.historyRecord(joinPoint)).isSameAs(failure);

		final ArgumentCaptor<RecordEmailDeliveryCommand> captor =
			ArgumentCaptor.forClass(RecordEmailDeliveryCommand.class);
		verify(useCase, times(2)).record(captor.capture());
		assertThat(captor.getAllValues().get(1).errorCode()).isEqualTo("GLOB00001");
		log.info("Unknown email failure history verified. errorCode={}",
			captor.getAllValues().get(1).errorCode());
	}

	private ProceedingJoinPoint joinPoint() {
		final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("customer@example.com")))
			.subject("리포트")
			.body("본문")
			.build();
		when(joinPoint.getArgs()).thenReturn(new Object[] {new SendEmailCommand(message)});
		return joinPoint;
	}
}
