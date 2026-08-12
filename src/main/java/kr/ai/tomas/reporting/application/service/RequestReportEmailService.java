package kr.ai.tomas.reporting.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Qualifier;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.RequestReportEmailUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportEmailRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.reporting.domain.ReportId;

/** 리포트 이메일 발송을 전용 Executor에 제출하는 Application Service입니다. */
@UseCase
public class RequestReportEmailService implements RequestReportEmailUseCase {
	private final SendReportEmailUseCase sendReportEmailUseCase;
	private final Executor reportEmailExecutor;
	private final Clock clock;

	/**
	 * 비동기 발송에 필요한 UseCase, Executor와 Clock을 구성합니다.
	 *
	 * @param sendReportEmailUseCase 실제 리포트 이메일 발송 UseCase
	 * @param reportEmailExecutor 리포트 이메일 발송 전용 Executor
	 * @param clock 요청 시각 기준 Clock
	 */
	public RequestReportEmailService(
		final SendReportEmailUseCase sendReportEmailUseCase,
		@Qualifier("reportEmailExecutor") final Executor reportEmailExecutor,
		final Clock clock
	) {
		this.sendReportEmailUseCase = sendReportEmailUseCase;
		this.reportEmailExecutor = reportEmailExecutor;
		this.clock = clock;
	}

	/**
	 * 요청값을 동기 검증한 후 이메일 발송을 비동기 작업으로 제출합니다.
	 *
	 * @param command 리포트 이메일 발송 명령
	 * @return HTTP 응답에 사용할 접수 결과
	 */
	@Override
	public ReportEmailRequestResult requestReportEmail(final SendReportEmailCommand command) {
		final ReportId reportId = command.toReportId();
		command.toRecipient();
		reportEmailExecutor.execute(() -> sendSafely(command));
		return new ReportEmailRequestResult(
			UUID.randomUUID(), reportId.value(), ReportRequestStatus.ACCEPTED, Instant.now(clock));
	}

	/**
	 * 비동기 예외가 실행기 스레드의 미처리 예외로 노출되지 않도록 경계를 종료합니다.
	 * 발송 UseCase의 EventTracked AOP가 실패 실행과 오류 상세를 먼저 저장합니다.
	 */
	private void sendSafely(final SendReportEmailCommand command) {
		try {
			sendReportEmailUseCase.sendReportEmail(command);
		} catch (final RuntimeException ignored) {
			// 실패는 SendReportEmailUseCase의 EventTracked AOP에서 저장합니다.
		}
	}
}
