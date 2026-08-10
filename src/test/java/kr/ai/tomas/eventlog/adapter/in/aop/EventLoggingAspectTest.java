package kr.ai.tomas.eventlog.adapter.in.aop;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;

class EventLoggingAspectTest {
	private final RecordEventExecutionUseCase useCase = mock(RecordEventExecutionUseCase.class);
	private final EventTraceContext traceContext = new EventTraceContext();
	private final EventLoggingAspect aspect = new EventLoggingAspect(useCase, traceContext,
		Clock.fixed(Instant.parse("2026-08-10T03:00:00Z"), ZoneOffset.UTC));
	private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
	private final EventTracked eventTracked = mock(EventTracked.class);

	@BeforeEach
	void setUp() {
		final Signature signature = mock(Signature.class);
		when(signature.getName()).thenReturn("execute");
		when(signature.toLongString()).thenReturn("SampleService.execute()");
		when(joinPoint.getSignature()).thenReturn(signature);
		when(eventTracked.serviceCode()).thenReturn(EventServiceCode.REPORTING);
		when(eventTracked.propagation()).thenReturn(EventTracePropagation.REQUIRED);
		traceContext.push(EventTrace.original(new EventId(
			"2026081003000000REPT" + "a".repeat(32) + "00")));
	}

	@AfterEach
	void tearDown() {
		traceContext.pop();
	}

	@Test
	void 성공한_실행을_기록하고_결과를_반환한다() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");

		final Object result = aspect.log(joinPoint, eventTracked);

		assertThat(result).isEqualTo("result");
		verify(useCase).prepareOriginal(any(EventTrace.class));
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	@Test
	void 실패한_실행을_기록하고_원래_예외를_다시_발생시킨다() throws Throwable {
		final IllegalStateException failure = new IllegalStateException("실행 실패");
		when(joinPoint.proceed()).thenThrow(failure);

		assertThatThrownBy(() -> aspect.log(joinPoint, eventTracked)).isSameAs(failure);
		verify(useCase).recordFailure(argThat(this::validCommand), same(failure));
	}

	@Test
	void 로그_저장_실패는_비즈니스_성공_결과를_변경하지_않는다() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");
		doThrow(new IllegalStateException("DB 실패")).when(useCase)
			.recordSuccess(any(RecordEventExecutionCommand.class));

		assertThat(aspect.log(joinPoint, eventTracked)).isEqualTo("result");
	}

	@Test
	void 원거래_준비_실패는_비즈니스_성공_결과를_변경하지_않는다() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");
		doThrow(new IllegalStateException("비동기 큐 포화")).when(useCase)
			.prepareOriginal(any(EventTrace.class));

		assertThat(aspect.log(joinPoint, eventTracked)).isEqualTo("result");
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	@Test
	void 후속_거래는_원거래_준비를_다시_요청하지_않는다() throws Throwable {
		traceContext.pop();
		traceContext.push(EventTrace.original(new EventId(
			"2026081003000000REPT" + "a".repeat(32) + "00")).next());
		when(joinPoint.proceed()).thenReturn("result");

		assertThat(aspect.log(joinPoint, eventTracked)).isEqualTo("result");
		verify(useCase, never()).prepareOriginal(any(EventTrace.class));
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	private boolean validCommand(final RecordEventExecutionCommand command) {
		return command.serviceCode() == EventServiceCode.REPORTING
			&& command.eventName().equals("execute")
			&& command.methodSignature().equals("SampleService.execute()")
			&& command.elapsedMilliseconds() == 0L;
	}
}
