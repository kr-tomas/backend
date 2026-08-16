package kr.ai.tomas.eventlog.adapter.in.aop;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventIdGenerator;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceAspect;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.retry.RetryAspect;
import kr.ai.tomas.common.retry.RetryExecutionMode;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.port.in.RecordEventExecutionUseCase;

class EventLoggingAspectTest {
	private final RecordEventExecutionUseCase useCase = mock(RecordEventExecutionUseCase.class);
	private final EventTraceContext traceContext = new EventTraceContext();
	private final EventLoggingAspect aspect = new EventLoggingAspect(useCase, traceContext, new EventInvocationTracker(),
		Clock.fixed(Instant.parse("2026-08-10T03:00:00Z"), ZoneOffset.UTC));
	private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
	private final EventTracked eventTracked = mock(EventTracked.class);

	@BeforeEach
	void setUp() {
		final Signature signature = mock(Signature.class);
		when(signature.getName()).thenReturn("execute");
		when(signature.toShortString()).thenReturn("SampleService.execute()");
		when(signature.toLongString()).thenReturn("SampleService.execute()");
		when(joinPoint.getSignature()).thenReturn(signature);
		when(eventTracked.serviceCode()).thenReturn(EventServiceCode.REPORTING);
		when(eventTracked.propagation()).thenReturn(EventTracePropagation.REQUIRED);
		traceContext.push(EventTrace.original(new EventId(
			"2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")));
	}

	@Test
	void 추적_컨텍스트_시작을_이벤트_로깅_AOP에서_기록한다() throws Throwable {
		final Logger logger = (Logger)LoggerFactory.getLogger(EventLoggingAspect.class);
		final Level originalLevel = logger.getLevel();
		final ListAppender<ILoggingEvent> appender = new ListAppender<>();
		logger.setLevel(Level.DEBUG);
		appender.start();
		logger.addAppender(appender);
		when(joinPoint.proceed()).thenReturn("result");

		try {
			aspect.log(joinPoint, eventTracked);
		} finally {
			logger.detachAppender(appender);
			logger.setLevel(originalLevel);
			appender.stop();
		}

		assertThat(appender.list)
			.extracting(ILoggingEvent::getFormattedMessage)
			.anySatisfy(message -> assertThat(message)
				.contains("Event trace context started.", "method=SampleService.execute()", "propagation=REQUIRED")
				.contains("orgEventId=", "trzEventId="));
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
	void 이벤트_인자가_있으면_실제_이벤트_타입을_기록한다() throws Throwable {
		final RecordEventExecutionCommand event = RecordEventExecutionCommand.builder()
			.trace(traceContext.current())
			.build();
		when(joinPoint.getArgs()).thenReturn(new Object[] {event});
		when(joinPoint.proceed()).thenReturn("result");

		aspect.log(joinPoint, eventTracked);

		verify(useCase).recordSuccess(argThat(command ->
			command.eventName().equals("RecordEventExecutionCommand")));
	}

	@Test
	void 프록시는_대상_메서드에서_EventTracked를_조회해_실행을_기록한다() {
		final AspectJProxyFactory factory = new AspectJProxyFactory(new TrackedLoggingTarget());
		factory.addAspect(aspect);
		final TrackedLoggingTarget target = factory.getProxy();

		assertThat(target.execute()).isEqualTo("result");
		verify(useCase).prepareOriginal(any(EventTrace.class));
		verify(useCase).recordSuccess(argThat(command -> command.serviceCode() == EventServiceCode.REPORTING
			&& command.eventName().equals("execute")
			&& command.methodSignature().contains("TrackedLoggingTarget.execute()")));
	}

	@Test
	void 비동기_재시도_스레드에서도_AOP_어노테이션을_조회하고_거래를_기록한다() {
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			final AspectJProxyFactory factory = new AspectJProxyFactory(new AsyncTrackedTarget());
			factory.addAspect(new RetryAspect(delay -> { }, traceContext, executor));
			final Clock clock = Clock.fixed(Instant.parse("2026-08-10T03:00:00Z"), ZoneOffset.UTC);
			factory.addAspect(new EventTraceAspect(new EventIdGenerator(clock, new ObjectIdGenerator(clock)),
				traceContext));
			factory.addAspect(aspect);
			final AsyncTrackedTarget target = factory.getProxy();

			assertThat(target.execute().join()).isEqualTo("result");
			verify(useCase).prepareOriginal(any(EventTrace.class));
			verify(useCase).recordSuccess(argThat(command -> command.eventName().equals("execute")));
		}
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
	void 호출_추적_실패는_비즈니스_성공_결과를_변경하지_않는다() throws Throwable {
		final EventInvocationTracker failingTracker = mock(EventInvocationTracker.class);
		when(failingTracker.begin(any())).thenThrow(new IllegalStateException("호출 순번 초과"));
		when(joinPoint.proceed()).thenReturn("result");
		final EventLoggingAspect failingAspect = new EventLoggingAspect(useCase, traceContext, failingTracker,
			Clock.fixed(Instant.parse("2026-08-10T03:00:00Z"), ZoneOffset.UTC));

		assertThat(failingAspect.log(joinPoint, eventTracked)).isEqualTo("result");
		verify(useCase, never()).recordSuccess(any());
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
	void 거래_이벤트_준비_실패는_비즈니스_성공_결과를_변경하지_않는다() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");
		doThrow(new IllegalStateException("비동기 큐 포화")).when(useCase).prepareTransaction(any());

		assertThat(aspect.log(joinPoint, eventTracked)).isEqualTo("result");
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	@Test
	void 후속_거래는_원거래_준비를_다시_요청하지_않는다() throws Throwable {
		traceContext.pop();
		traceContext.push(EventTrace.original(new EventId(
			"2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")).next());
		when(joinPoint.proceed()).thenReturn("result");

		assertThat(aspect.log(joinPoint, eventTracked)).isEqualTo("result");
		verify(useCase, never()).prepareOriginal(any(EventTrace.class));
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	@Test
	void 비동기_실행은_Future가_성공한_시점에_기록한다() throws Throwable {
		final CompletableFuture<String> future = new CompletableFuture<>();
		when(joinPoint.proceed()).thenReturn(future);

		final Object result = aspect.log(joinPoint, eventTracked);
		verify(useCase, never()).recordSuccess(any());
		future.complete("result");

		assertThat(((CompletableFuture<?>)result).join()).isEqualTo("result");
		verify(useCase).recordSuccess(argThat(this::validCommand));
	}

	@Test
	void 비동기_실행은_Future가_실패한_시점에_실패를_기록한다() throws Throwable {
		final IllegalStateException failure = new IllegalStateException("비동기 실패");
		when(joinPoint.proceed()).thenReturn(CompletableFuture.failedFuture(failure));

		final Object result = aspect.log(joinPoint, eventTracked);

		assertThatThrownBy(() -> ((CompletableFuture<?>)result).join()).hasCause(failure);
		verify(useCase).recordFailure(argThat(this::validCommand), same(failure));
	}

	@Test
	void 재시도할_때마다_실패와_최종_성공을_거래_이벤트로_기록한다() throws Throwable {
		final ProceedingJoinPoint retryJoinPoint = mock(ProceedingJoinPoint.class);
		final MethodSignature retrySignature = mock(MethodSignature.class);
		when(retryJoinPoint.getSignature()).thenReturn(retrySignature);
		when(retrySignature.toShortString()).thenReturn("ReliableEventPublisher.publishAsync(..)");
		when(retrySignature.getReturnType()).thenReturn(String.class);
		when(retryJoinPoint.proceed()).thenAnswer(invocation -> aspect.log(joinPoint, eventTracked));
		final HttpServerErrorException firstFailure =
			new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
		when(joinPoint.proceed()).thenThrow(firstFailure).thenReturn("success");
		final RetryableOperation retry = retryOnce();
		final RetryAspect retryAspect = new RetryAspect(delay -> { }, traceContext, Runnable::run);

		assertThat(retryAspect.retry(retryJoinPoint, retry)).isEqualTo("success");

		final InOrder records = inOrder(useCase);
		records.verify(useCase).recordFailure(argThat(this::validCommand), same(firstFailure));
		records.verify(useCase).recordSuccess(argThat(this::validCommand));
		verify(useCase, times(2)).prepareOriginal(any(EventTrace.class));
	}

	/** 한 번 재시도하는 동기 정책을 생성합니다. */
	@SuppressWarnings("unchecked")
	private RetryableOperation retryOnce() {
		final RetryableOperation retry = mock(RetryableOperation.class);
		when(retry.retryCount()).thenReturn(1);
		when(retry.immediateRetryCount()).thenReturn(1);
		when(retry.initialDelayMillis()).thenReturn(0L);
		when(retry.delayMultiplier()).thenReturn(1.0);
		when(retry.maxDelayMillis()).thenReturn(0L);
		when(retry.retryableStatusCodes()).thenReturn(new int[] {500});
		when(retry.retryableExceptions()).thenReturn(new Class[0]);
		when(retry.retryOnAnyException()).thenReturn(false);
		when(retry.mode()).thenReturn(RetryExecutionMode.SYNC);
		return retry;
	}

	private boolean validCommand(final RecordEventExecutionCommand command) {
		return command.serviceCode() == EventServiceCode.REPORTING
			&& command.eventName().equals("execute")
			&& command.methodSignature().equals("SampleService.execute()")
			&& command.elapsedMilliseconds() == 0L;
	}

	public static class TrackedLoggingTarget {
		@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
		public String execute() {
			return "result";
		}
	}

	public static class AsyncTrackedTarget {
		@RetryableOperation(retryCount = 0, immediateRetryCount = 0, mode = RetryExecutionMode.ASYNC)
		@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
		public CompletableFuture<String> execute() {
			return CompletableFuture.completedFuture("result");
		}
	}
}
