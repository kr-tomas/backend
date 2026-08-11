package kr.ai.tomas.common.logging;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class MethodCallLoggingAspectTest {
	private final Logger logger = (Logger)LoggerFactory.getLogger(MethodCallLoggingAspect.class);
	private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
	private final MethodCallLoggingAspect aspect = new MethodCallLoggingAspect(new LogValueFormatter());

	@BeforeEach
	void setUp() {
		logger.setLevel(Level.DEBUG);
		appender.start();
		logger.addAppender(appender);
	}

	@AfterEach
	void tearDown() {
		logger.detachAppender(appender);
		appender.stop();
	}

	@Test
	void 함수의_매개변수와_반환값을_동일한_호출_정보로_기록한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint("result");

		assertThat(aspect.logMethodCall(joinPoint)).isEqualTo("result");

		final List<String> messages = messages();
		assertThat(messages).hasSize(2);
		assertThat(messages.get(0))
			.contains("METHOD CALL", "sequence=01", "depth=0", "SampleTarget.execute", "value=\"input\"");
		assertThat(messages.get(1))
			.contains("METHOD RETURN", "sequence=01", "depth=0", "result=\"result\"", "elapsedMs=");
		assertThat(callId(messages.get(0))).isEqualTo(callId(messages.get(1)));
	}

	@Test
	void 비동기_함수는_future가_완료된_시점의_반환값을_기록한다() throws Throwable {
		final CompletableFuture<String> future = new CompletableFuture<>();
		final CompletableFuture<?> returned = (CompletableFuture<?>)aspect.logMethodCall(joinPoint(future));

		assertThat(messages()).hasSize(1);
		future.complete("completed");

		assertThat(returned.join()).isEqualTo("completed");
		assertThat(messages()).hasSize(2);
		assertThat(messages().get(1)).contains("METHOD RETURN", "result=\"completed\"");
	}

	@Test
	void 중첩_함수는_동일한_callId에서_호출순서와_깊이가_증가한다() throws Throwable {
		final ProceedingJoinPoint inner = joinPoint("inner-result");
		final ProceedingJoinPoint outer = joinPoint(null);
		when(outer.proceed()).thenAnswer(invocation -> aspect.logMethodCall(inner));

		assertThat(aspect.logMethodCall(outer)).isEqualTo("inner-result");

		final List<String> messages = messages();
		assertThat(messages).hasSize(4);
		assertThat(messages.get(0)).contains("METHOD CALL", "sequence=01", "depth=0");
		assertThat(messages.get(1)).contains("METHOD CALL", "sequence=02", "depth=1");
		assertThat(messages.get(2)).contains("METHOD RETURN", "sequence=02", "depth=1");
		assertThat(messages.get(3)).contains("METHOD RETURN", "sequence=01", "depth=0");
		assertThat(messages).extracting(this::callId).containsOnly(callId(messages.get(0)));
	}

	@Test
	void 예외가_발생하면_예외_정보를_기록하고_그대로_전파한다() throws Throwable {
		final ProceedingJoinPoint joinPoint = joinPoint(null);
		when(joinPoint.proceed()).thenThrow(new IllegalArgumentException("invalid"));

		assertThatThrownBy(() -> aspect.logMethodCall(joinPoint))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("invalid");
		assertThat(messages().get(1)).contains("METHOD THROW", "IllegalArgumentException(message=invalid)");
	}

	private ProceedingJoinPoint joinPoint(final Object result) throws Throwable {
		final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
		final MethodSignature signature = mock(MethodSignature.class);
		when(joinPoint.getTarget()).thenReturn(new SampleTarget());
		when(joinPoint.getSignature()).thenReturn(signature);
		when(signature.getName()).thenReturn("execute");
		when(signature.getParameterNames()).thenReturn(new String[] {"value"});
		when(joinPoint.getArgs()).thenReturn(new Object[] {"input"});
		when(joinPoint.proceed()).thenReturn(result);
		return joinPoint;
	}

	private List<String> messages() {
		return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
	}

	private String callId(final String message) {
		final int start = message.indexOf("callId=") + "callId=".length();
		return message.substring(start, message.indexOf(',', start));
	}

	private static final class SampleTarget {
	}
}
