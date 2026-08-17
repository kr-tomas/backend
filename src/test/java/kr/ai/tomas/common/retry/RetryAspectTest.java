package kr.ai.tomas.common.retry;

import static kr.ai.tomas.common.retry.annotation.RetryableOperation.*;
import static kr.ai.tomas.common.retry.exception.RetryErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventIdGenerator;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.retry.exception.RetryException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class RetryAspectTest {
	private final EventTraceContext eventTraceContext = new EventTraceContext();

	@Test
	void 재시도_가능한_상태는_즉시_재시도_후_최대_지연시간까지_백오프한다() throws Throwable {
		final List<Long> delays = new ArrayList<>();
		final RetryAspect aspect = aspect(delays::add);
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed())
			.thenThrow(serverError())
			.thenThrow(serverError())
			.thenThrow(serverError())
			.thenThrow(serverError())
			.thenThrow(serverError())
			.thenReturn("success");

		final Object result = aspect.retry(joinPoint,
			retry(new RetrySettings(5, 2, 1_000, 2.0, 2_000, RetryExecutionMode.SYNC)));

		log.info("Retry completed. result={}, delays={}", result, delays);
		assertThat(result).isEqualTo("success");
		assertThat(delays).containsExactly(1_000L, 2_000L, 2_000L);
		verify(joinPoint, times(6)).proceed();
	}

	@Test
	void 재시도_불가능한_상태는_즉시_예외를_반환한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed()).thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));
		final RetryableOperation retry = retry(
			new RetrySettings(5, 2, 1_000, 2.0, 30_000, RetryExecutionMode.SYNC));
		when(retry.retryableExceptions()).thenReturn(retryableExceptions(RestClientException.class));

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint, retry))
			.isInstanceOf(HttpClientErrorException.class);
		verify(joinPoint).proceed();
	}

	@Test
	void HTTP_응답이_없는_통신_예외는_예외_타입으로_판별해_재시도한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed())
			.thenThrow(new IllegalStateException(new RestClientException("connection failed")))
			.thenReturn("success");
		final RetryableOperation retry = retry(new RetrySettings(1, 1, 0, 1.0, 0, RetryExecutionMode.SYNC));
		when(retry.retryableExceptions()).thenReturn(retryableExceptions(RestClientException.class));

		assertThat(aspect(delay -> { }).retry(joinPoint, retry)).isEqualTo("success");
		verify(joinPoint, times(2)).proceed();
	}

	@Test
	void 재시도_대상이_아닌_공통_예외는_에러코드를_기록하고_즉시_중단한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed()).thenThrow(new RetryException(RETRY_CONFIGURATION_INVALID));

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(1, 1, 0, 1.0, 0, RetryExecutionMode.SYNC))))
			.isInstanceOf(RetryException.class)
			.hasFieldOrPropertyWithValue("code", "RETR00001");
		verify(joinPoint).proceed();
	}

	@Test
	void 원인_예외의_상태를_확인하고_설정한_횟수까지만_재시도한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed()).thenThrow(new IllegalStateException(serverError()));

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(1, 1, 0, 1.0, 0, RetryExecutionMode.SYNC))))
			.isInstanceOf(IllegalStateException.class);
		verify(joinPoint, times(2)).proceed();
	}

	@Test
	void 비동기_무제한_재시도는_호출_추적정보를_전파하고_성공할_때까지_수행한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(CompletableFuture.class);
		final AtomicInteger attempts = new AtomicInteger();
		when(joinPoint.proceed()).thenAnswer(invocation -> {
			assertThat(eventTraceContext.find()).isPresent();
			return attempts.incrementAndGet() < 3
				? CompletableFuture.failedFuture(serverError())
				: CompletableFuture.completedFuture("success");
		});
		final EventTrace trace = new EventIdGenerator(Clock.systemUTC(), new ObjectIdGenerator(Clock.systemUTC()))
			.generate(EventServiceCode.EXCHANGE);
		eventTraceContext.push(trace);
		try {
			final Object result = aspect(delay -> { }).retry(joinPoint,
				retry(new RetrySettings(UNLIMITED, 2, 1_000, 2.0, 30_000, RetryExecutionMode.ASYNC)));

			assertThat(((CompletableFuture<?>)result).join()).isEqualTo("success");
			assertThat(attempts).hasValue(3);
		} finally {
			eventTraceContext.pop();
		}
	}

	@Test
	void 비동기_재시도는_CompletableFuture_반환형만_허용한다() {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(1, 0, 1, 1.0, 1, RetryExecutionMode.ASYNC))))
			.isInstanceOf(RetryException.class)
			.hasFieldOrPropertyWithValue("code", "RETR00003");
	}

	@Test
	void 동기_무제한과_잘못된_백오프_설정은_허용하지_않는다() {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(UNLIMITED, 0, 1_000, 2.0, 30_000, RetryExecutionMode.SYNC))))
			.isInstanceOf(RetryException.class)
			.hasFieldOrPropertyWithValue("code", "RETR00001");
		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(1, 2, 2_000, 0.5, 1_000, RetryExecutionMode.SYNC))))
			.isInstanceOf(RetryException.class);

		final RetryableOperation emptyPolicy = retry(
			new RetrySettings(1, 0, 0, 1.0, 0, RetryExecutionMode.SYNC));
		when(emptyPolicy.retryableStatusCodes()).thenReturn(new int[0]);
		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint, emptyPolicy))
			.isInstanceOf(RetryException.class)
			.hasFieldOrPropertyWithValue("code", "RETR00001");
	}

	@Test
	void 최대_지연시간이_초기_지연시간보다_작으면_허용하지_않는다() {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);

		assertThatThrownBy(() -> aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(1, 0, 2_000, 1.0, 1_000, RetryExecutionMode.SYNC))))
			.isInstanceOf(RetryException.class)
			.hasFieldOrPropertyWithValue("code", "RETR00001");
	}

	@Test
	void 재시도_대기_인터럽트는_스레드_상태를_보존한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed()).thenThrow(serverError());
		try {
			assertThatThrownBy(() -> aspect(delay -> {
				throw new InterruptedException("interrupted");
			}).retry(joinPoint, retry(new RetrySettings(1, 0, 1, 1.0, 1, RetryExecutionMode.SYNC))))
				.isInstanceOf(RetryException.class)
				.hasFieldOrPropertyWithValue("code", "RETR00002");
			assertThat(Thread.currentThread().isInterrupted()).isTrue();
		} finally {
			Thread.interrupted();
		}
	}

	@Test
	void 이벤트성_작업은_HTTP_상태가_없는_예외도_재시도한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(String.class);
		when(joinPoint.proceed()).thenThrow(new IllegalStateException("publish failed")).thenReturn("success");
		final RetryableOperation retry = retry(new RetrySettings(1, 1, 0, 1.0, 0, RetryExecutionMode.SYNC));
		when(retry.retryOnAnyException()).thenReturn(true);

		assertThat(aspect(delay -> { }).retry(joinPoint, retry)).isEqualTo("success");
		verify(joinPoint, times(2)).proceed();
	}

	@Test
	void 추적정보가_없는_비동기_작업의_Error는_CompletionException으로_전달한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(CompletableFuture.class);
		when(joinPoint.proceed()).thenThrow(new AssertionError("fatal"));
		final RetryableOperation retry = retry(new RetrySettings(0, 0, 0, 1.0, 0, RetryExecutionMode.ASYNC));

		final CompletableFuture<?> result = (CompletableFuture<?>)aspect(delay -> { }).retry(joinPoint, retry);

		assertThatThrownBy(result::join).hasRootCauseInstanceOf(AssertionError.class);
	}

	@Test
	void 추적정보가_없는_비동기_작업도_성공_결과를_반환한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(CompletableFuture.class);
		when(joinPoint.proceed()).thenReturn(CompletableFuture.completedFuture("success"));

		final CompletableFuture<?> result = (CompletableFuture<?>)aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(0, 0, 0, 1.0, 0, RetryExecutionMode.ASYNC)));

		assertThat(result.join()).isEqualTo("success");
	}

	@Test
	void 비동기_재시도_횟수가_소진되면_실패_Future를_반환한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(CompletableFuture.class);
		when(joinPoint.proceed()).thenReturn(CompletableFuture.failedFuture(serverError()));

		final CompletableFuture<?> result = (CompletableFuture<?>)aspect(delay -> { }).retry(joinPoint,
			retry(new RetrySettings(0, 0, 0, 1.0, 0, RetryExecutionMode.ASYNC)));

		assertThatThrownBy(result::join).hasRootCauseInstanceOf(HttpServerErrorException.class);
	}

	/** 테스트 대상 Aspect를 동기 실행 Executor와 함께 생성합니다. */
	private RetryAspect aspect(final RetrySleeper sleeper) {
		return new RetryAspect(sleeper, eventTraceContext, Runnable::run);
	}

	/** 테스트용 재시도 어노테이션 설정을 생성합니다. */
	private RetryableOperation retry(final RetrySettings settings) {
		final RetryableOperation retry = mock(RetryableOperation.class);
		when(retry.retryCount()).thenReturn(settings.retryCount());
		when(retry.immediateRetryCount()).thenReturn(settings.immediateRetryCount());
		when(retry.initialDelayMillis()).thenReturn(settings.initialDelayMillis());
		when(retry.delayMultiplier()).thenReturn(settings.multiplier());
		when(retry.maxDelayMillis()).thenReturn(settings.maxDelayMillis());
		when(retry.retryableStatusCodes()).thenReturn(new int[] {429, 500});
		when(retry.retryableExceptions()).thenReturn(retryableExceptions());
		when(retry.retryOnAnyException()).thenReturn(false);
		when(retry.mode()).thenReturn(settings.mode());
		return retry;
	}

	private record RetrySettings(
		int retryCount,
		int immediateRetryCount,
		long initialDelayMillis,
		double multiplier,
		long maxDelayMillis,
		RetryExecutionMode mode
	) {
	}

	/** 테스트용 재시도 예외 타입 배열을 타입 안전하게 생성합니다. */
	@SafeVarargs
	private final Class<? extends Throwable>[] retryableExceptions(
		final Class<? extends Throwable>... exceptionTypes
	) {
		return exceptionTypes;
	}

	/** 지정한 반환형을 가진 테스트용 호출 지점을 생성합니다. */
	private ProceedingJoinPoint joinPoint(final Class<?> returnType) {
		final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
		final MethodSignature signature = mock(MethodSignature.class);
		when(joinPoint.getSignature()).thenReturn(signature);
		when(signature.getReturnType()).thenReturn(returnType);
		when(signature.toShortString()).thenReturn("ExternalClient.call()");
		return joinPoint;
	}

	/** HTTP 500 테스트 예외를 생성합니다. */
	private HttpServerErrorException serverError() {
		return new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
	}
}
