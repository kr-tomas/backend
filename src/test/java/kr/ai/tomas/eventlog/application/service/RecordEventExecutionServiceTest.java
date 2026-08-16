package kr.ai.tomas.eventlog.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;
import kr.ai.tomas.eventlog.application.port.out.EventExecutionLogPort;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;

class RecordEventExecutionServiceTest {
	private static final Instant STARTED_AT = Instant.parse("2026-08-10T03:00:00Z");
	private static final Instant COMPLETED_AT = Instant.parse("2026-08-10T03:00:01Z");

	@Test
	void 원거래_준비를_저장_포트에_전달한다() {
		final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
		final RecordEventExecutionService service = new RecordEventExecutionService(port);
		final EventTrace trace = trace();

		service.prepareOriginal(trace);

		verify(port).saveOriginal(trace);
	}

	@Test
	void 거래_이벤트_준비를_저장_포트에_전달한다() {
		final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
		final RecordEventExecutionService service = new RecordEventExecutionService(port);
		final PrepareEventTransactionCommand command = PrepareEventTransactionCommand.builder()
			.trace(trace())
			.serviceCode(EventServiceCode.ANALYSIS)
			.eventName("RequestedEvent")
			.startedAt(STARTED_AT)
			.build();

		service.prepareTransaction(command);

		verify(port).saveTransaction(command);
	}

	@Test
	void 성공한_이벤트_실행을_저장한다() {
		final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
		final RecordEventExecutionService service = new RecordEventExecutionService(port);

		service.recordSuccess(command());

		final ArgumentCaptor<EventExecutionLog> captor = ArgumentCaptor.forClass(EventExecutionLog.class);
		verify(port).save(captor.capture());
		assertThat(captor.getValue().status()).isEqualTo(EventExecutionStatus.SUCCESS);
		assertThat(captor.getValue().failure()).isNull();
		assertThat(captor.getValue().elapsedMilliseconds()).isEqualTo(1000L);
	}

	@Test
	void 실패한_이벤트_실행과_예외_상세를_저장한다() {
		final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
		final RecordEventExecutionService service = new RecordEventExecutionService(port);
		final IllegalStateException failure = new IllegalStateException("분석 실패");

		service.recordFailure(command(), failure);

		final ArgumentCaptor<EventExecutionLog> captor = ArgumentCaptor.forClass(EventExecutionLog.class);
		verify(port).save(captor.capture());
		assertThat(captor.getValue().status()).isEqualTo(EventExecutionStatus.FAILED);
		assertThat(captor.getValue().failure().errorCode()).isEqualTo("GLOB00001");
		assertThat(captor.getValue().failure().exceptionType()).isEqualTo(IllegalStateException.class.getName());
		assertThat(captor.getValue().failure().errorMessage()).isEqualTo("분석 실패");
		assertThat(captor.getValue().failure().stackTrace()).contains("IllegalStateException: 분석 실패");
	}

	@Test
	void 원인_예외의_프로젝트_오류_코드를_저장한다() {
		final EventExecutionLogPort port = mock(EventExecutionLogPort.class);
		final RecordEventExecutionService service = new RecordEventExecutionService(port);
		final GlobalException projectException = new GlobalException("TEST00001", "프로젝트 오류");
		final IllegalStateException wrappedException = new IllegalStateException("래핑 오류", projectException);

		service.recordFailure(command(), wrappedException);

		final ArgumentCaptor<EventExecutionLog> captor = ArgumentCaptor.forClass(EventExecutionLog.class);
		verify(port).save(captor.capture());
		assertThat(captor.getValue().failure().errorCode()).isEqualTo("TEST00001");
	}

	private static RecordEventExecutionCommand command() {
		return RecordEventExecutionCommand.builder()
			.trace(trace())
			.serviceCode(EventServiceCode.ANALYSIS)
			.eventName("findReferenceRates")
			.methodSignature("FindReferenceRatesService.findReferenceRates()")
			.methodSequenceNumber("01")
			.spanId(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"))
			.retryAttempt(0)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.build();
	}

	private static EventTrace trace() {
		return EventTrace.original(new EventId("2026081003000000ANLY" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
