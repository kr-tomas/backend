package kr.ai.tomas.eventlog.adapter.in.aop;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Order(1)
@Component
@RequiredArgsConstructor
public class EventLoggingAspect {
	private final RecordEventExecutionUseCase recordEventExecutionUseCase;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 추적 대상 이벤트의 성공 또는 실패 실행 이력을 저장합니다. */
	@Around("@annotation(eventTracked)")
	public Object log(final ProceedingJoinPoint joinPoint, final EventTracked eventTracked) throws Throwable {
		final EventTrace trace = eventTraceContext.current();
		final Instant startedAt = Instant.now(clock);
		if (trace.trzEventId().sequence() == 1) {
			prepareOriginalSafely(trace);
		}
		try {
			final Object result = joinPoint.proceed();
			recordSafely(command(joinPoint, eventTracked, trace, startedAt), null);
			return result;
		} catch (final Throwable throwable) {
			recordSafely(command(joinPoint, eventTracked, trace, startedAt), throwable);
			throw throwable;
		}
	}

	/** 비동기 원거래 준비 요청 실패가 비즈니스 실행을 방해하지 않도록 격리합니다. */
	private void prepareOriginalSafely(final EventTrace trace) {
		try {
			recordEventExecutionUseCase.prepareOriginal(trace);
		} catch (final RuntimeException loggingException) {
			log.error("Original event log preparation failed. orgEventId={}, trzEventId={}",
				trace.orgEventId(), trace.trzEventId(), loggingException);
		}
	}

	/** 현재 실행 정보를 저장 명령으로 변환합니다. */
	private RecordEventExecutionCommand command(
		final ProceedingJoinPoint joinPoint,
		final EventTracked eventTracked,
		final EventTrace trace,
		final Instant startedAt
	) {
		final Instant completedAt = Instant.now(clock);
		return RecordEventExecutionCommand.builder()
			.trace(trace)
			.serviceCode(eventTracked.serviceCode())
			.eventName(joinPoint.getSignature().getName())
			.methodSignature(joinPoint.getSignature().toLongString())
			.startedAt(startedAt)
			.completedAt(completedAt)
			.elapsedMilliseconds(Duration.between(startedAt, completedAt).toMillis())
			.build();
	}

	/** 로그 저장 실패가 원래 비즈니스 실행 결과를 변경하지 않도록 격리합니다. */
	private void recordSafely(final RecordEventExecutionCommand command, final Throwable throwable) {
		try {
			if (throwable == null) {
				recordEventExecutionUseCase.recordSuccess(command);
			} else {
				recordEventExecutionUseCase.recordFailure(command, throwable);
			}
		} catch (final RuntimeException loggingException) {
			log.error("Event execution log storage failed. orgEventId={}, trzEventId={}, method={}",
				command.trace().orgEventId(), command.trace().trzEventId(), command.methodSignature(), loggingException);
		}
	}
}
