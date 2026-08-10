package kr.ai.tomas.eventlog.application.service;

import static kr.ai.tomas.common.execption.GlobalSystemErrorCode.*;
import static kr.ai.tomas.eventlog.config.EventLogAsyncConfig.*;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.execption.GlobalException;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;
import kr.ai.tomas.eventlog.application.port.out.EventExecutionLogPort;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;
import kr.ai.tomas.eventlog.domain.EventFailureDetail;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class RecordEventExecutionService implements RecordEventExecutionUseCase {
	private final EventExecutionLogPort eventExecutionLogPort;

	@Override
	@Async(EVENT_LOG_TASK_EXECUTOR)
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void prepareOriginal(final EventTrace trace) {
		eventExecutionLogPort.saveOriginal(trace);
	}

	@Override
	@Async(EVENT_LOG_TASK_EXECUTOR)
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void recordSuccess(final RecordEventExecutionCommand command) {
		eventExecutionLogPort.save(eventExecutionLog(command, EventExecutionStatus.SUCCESS, null));
	}

	@Override
	@Async(EVENT_LOG_TASK_EXECUTOR)
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void recordFailure(final RecordEventExecutionCommand command, final Throwable throwable) {
		final EventFailureDetail failure = EventFailureDetail.builder()
			.errorCode(errorCode(throwable))
			.exceptionType(throwable.getClass().getName())
			.errorMessage(throwable.getMessage())
			.stackTrace(stackTrace(throwable))
			.build();
		eventExecutionLogPort.save(eventExecutionLog(command, EventExecutionStatus.FAILED, failure));
	}

	/** 저장 명령을 이벤트 실행 로그로 변환합니다. */
	private EventExecutionLog eventExecutionLog(
		final RecordEventExecutionCommand command,
		final EventExecutionStatus status,
		final EventFailureDetail failure
	) {
		return EventExecutionLog.builder()
			.orgEventId(command.trace().orgEventId().value())
			.trzEventId(command.trace().trzEventId().value())
			.serviceCode(command.serviceCode())
			.eventName(command.eventName())
			.methodSignature(command.methodSignature())
			.status(status)
			.startedAt(command.startedAt())
			.completedAt(command.completedAt())
			.elapsedMilliseconds(command.elapsedMilliseconds())
			.failure(failure)
			.build();
	}

	/** 예외 스택 트레이스를 문자열로 변환합니다. */
	private String stackTrace(final Throwable throwable) {
		final StringWriter writer = new StringWriter();
		throwable.printStackTrace(new PrintWriter(writer));
		return writer.toString();
	}

	/** 원인 예외 체인에서 프로젝트 오류 코드를 찾고 없으면 공통 시스템 코드를 반환합니다. */
	private String errorCode(final Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof GlobalException globalException) {
				return globalException.getCode();
			}
			current = current.getCause();
		}
		return UNEXPECTED_ERROR.getCode();
	}
}
