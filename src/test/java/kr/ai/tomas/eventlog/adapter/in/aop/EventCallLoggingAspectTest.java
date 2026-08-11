package kr.ai.tomas.eventlog.adapter.in.aop;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;

class EventCallLoggingAspectTest {
	private final Logger logger = (Logger)LoggerFactory.getLogger(EventCallLoggingAspect.class);
	private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
	private final EventCallLoggingAspect aspect = new EventCallLoggingAspect(new EventLogValueFormatter());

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
	void 이벤트_송신과_수신을_동일한_callId와_순서로_기록한다() throws Throwable {
		final TestEvent request = new TestEvent(null, "request");
		final TestEvent response = new TestEvent(null, "response");
		final ProceedingJoinPoint receiver = joinPoint(
			new JoinPointFixture(new TestReceiver(), "receive", request, response));
		final ProceedingJoinPoint sender = joinPoint(
			new JoinPointFixture(new TestSender(), "publish", request, null));
		when(sender.proceed()).thenAnswer(invocation -> aspect.logReceive(receiver));

		assertThat(aspect.logSend(sender)).isEqualTo(response);

		final List<String> entries = entryMessages();
		assertThat(entries).hasSize(3);
		assertThat(entries.get(0))
			.contains("EVENT >>>>> REQ", "sequence=01", "depth=0", "sender=TestSender.publish",
				"event=TestEvent");
		assertThat(entries.get(1))
			.contains("EVENT <<<<< RES", "sequence=02", "depth=1", "receiver=TestReceiver.receive",
				"event=TestEvent");
		assertThat(entries.get(2))
			.contains("EVENT >>>>> REQ", "sequence=03", "status=AUTO_PUBLISH", "event=TestEvent");
		assertThat(entries).extracting(this::callId).containsOnly(callId(entries.get(0)));
	}

	@Test
	void 이벤트_수신_실패를_RES_방향과_예외로_기록한다() throws Throwable {
		final ProceedingJoinPoint receiver = joinPoint(new JoinPointFixture(
			new TestReceiver(), "receive", new TestEvent(null, "request"), null));
		when(receiver.proceed()).thenThrow(new IllegalStateException("failed"));

		assertThatThrownBy(() -> aspect.logReceive(receiver))
			.isInstanceOf(IllegalStateException.class)
			.hasMessage("failed");
		assertThat(messages().get(1))
			.contains("EVENT <<<<< RES", "status=FAILURE", "IllegalStateException(message=failed)");
	}

	private ProceedingJoinPoint joinPoint(final JoinPointFixture fixture) throws Throwable {
		final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
		final Signature signature = mock(Signature.class);
		when(joinPoint.getTarget()).thenReturn(fixture.target());
		when(joinPoint.getSignature()).thenReturn(signature);
		when(signature.getName()).thenReturn(fixture.method());
		when(joinPoint.getArgs()).thenReturn(new Object[] {fixture.event()});
		when(joinPoint.proceed()).thenReturn(fixture.result());
		return joinPoint;
	}

	private List<String> entryMessages() {
		return messages().stream().filter(message -> !message.contains("status=SUCCESS")).toList();
	}

	private List<String> messages() {
		return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
	}

	private String callId(final String message) {
		final int start = message.indexOf("callId=") + "callId=".length();
		return message.substring(start, message.indexOf(',', start));
	}

	private record TestEvent(EventTrace trace, String value) implements TraceableEvent {
	}

	private record JoinPointFixture(Object target, String method, Object event, Object result) {
	}

	private static final class TestSender {
	}

	private static final class TestReceiver {
	}
}
