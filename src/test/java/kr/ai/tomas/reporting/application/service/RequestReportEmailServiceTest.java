package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class RequestReportEmailServiceTest {
	private static final Instant NOW = Instant.parse("2026-08-12T03:00:00Z");

	/** 발송 작업을 Executor에 제출하고 즉시 접수 결과를 반환하는지 검증합니다. */
	@Test
	void 리포트_이메일_발송을_비동기로_접수한다() {
		/* given */
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final Executor executor = mock(Executor.class);
		final RequestReportEmailService service = new RequestReportEmailService(
			sendUseCase, executor, Clock.fixed(NOW, ZoneOffset.UTC));
		final SendReportEmailCommand command = new SendReportEmailCommand(
			"20260812-macroeconomic-report", "customer@example.com");
		log.info("Testing asynchronous report email request. reportId={}", command.reportId());

		/* when */
		final var result = service.requestReportEmail(command);

		/* then */
		assertThat(result.requestId()).isNotNull();
		assertThat(result.reportId()).isEqualTo(command.reportId());
		assertThat(result.status()).isEqualTo(ReportRequestStatus.ACCEPTED);
		assertThat(result.requestedAt()).isEqualTo(NOW);
		verifyNoInteractions(sendUseCase);
		final ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
		verify(executor).execute(taskCaptor.capture());
		taskCaptor.getValue().run();
		verify(sendUseCase).sendReportEmail(command);
	}

	/** 잘못된 요청은 비동기 작업으로 제출하지 않는지 검증합니다. */
	@Test
	void 잘못된_이메일은_비동기_작업으로_제출하지_않는다() {
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final Executor executor = mock(Executor.class);
		final RequestReportEmailService service = new RequestReportEmailService(
			sendUseCase, executor, Clock.fixed(NOW, ZoneOffset.UTC));

		assertThatThrownBy(() -> service.requestReportEmail(
			new SendReportEmailCommand("report", "invalid-email")))
			.isInstanceOf(kr.ai.tomas.notification.domain.email.exception.EmailException.class);
		verifyNoInteractions(executor, sendUseCase);
	}

	/** 비동기 발송 실패가 실행기 스레드 밖으로 전파되지 않는지 검증합니다. */
	@Test
	void 비동기_발송_실패는_실행기_경계에서_종료한다() {
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final Executor executor = mock(Executor.class);
		final RequestReportEmailService service = new RequestReportEmailService(
			sendUseCase, executor, Clock.fixed(NOW, ZoneOffset.UTC));
		final SendReportEmailCommand command = new SendReportEmailCommand(
			"report", "customer@example.com");
		doThrow(new IllegalStateException("SMTP connection failed"))
			.when(sendUseCase).sendReportEmail(command);

		service.requestReportEmail(command);
		final ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
		verify(executor).execute(taskCaptor.capture());
		assertThatCode(taskCaptor.getValue()::run).doesNotThrowAnyException();
	}
}
