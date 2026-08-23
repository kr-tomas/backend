package kr.ai.tomas.eventlog.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;
import kr.ai.tomas.eventlog.domain.EventFailureDetail;
import kr.ai.tomas.eventlog.domain.exception.EventLogException;

@Transactional
@SpringBootTest
class EventExecutionLogPersistenceAdapterTest {
	private static final Instant STARTED_AT = Instant.parse("2026-08-10T03:00:00Z");
	private static final Instant COMPLETED_AT = Instant.parse("2026-08-10T03:00:01Z");
	private static final String UUID_VALUE = "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa";
	private static final String ORIGINAL_EVENT_ID = "2026081012000012REPT" + UUID_VALUE + "00";
	private static final String TRANSACTION_EVENT_ID = "2026081012000012REPT" + UUID_VALUE + "01";
	private static final String NEXT_TRANSACTION_EVENT_ID = "2026081012000012REPT" + UUID_VALUE + "02";

	@Autowired
	EventExecutionLogPersistenceAdapter adapter;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM EVLG.error_trz_log");
		jdbcTemplate.update("DELETE FROM EVLG.trz_method_log");
		jdbcTemplate.update("DELETE FROM EVLG.trz_event_log");
		jdbcTemplate.update("DELETE FROM EVLG.org_event_log");
	}

	@Test
	void 시퀀스_00은_원거래_로그만_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));

		final Map<String, Object> original = jdbcTemplate.queryForMap(
			"SELECT * FROM EVLG.org_event_log WHERE org_event_id = ?", UUID_VALUE);
		assertThat(original)
			.containsEntry("ORG_EVENT_ID", UUID_VALUE)
			.containsEntry("TR_DT", "20260810")
			.containsEntry("TR_TM", "12000012")
			.containsEntry("SERVICE_CODE", "REPT")
			.containsEntry("SEQUENCE_NUMBER", "00");
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_event_log", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.error_trz_log", Long.class)).isZero();
	}

	@Test
	void 동일한_원본의_모든_이벤트를_일대다로_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		adapter.save(eventLog("collect"));

		assertThat(countByOriginalEventId("EVLG.org_event_log")).isEqualTo(1L);
		assertThat(countByOriginalEventId("EVLG.trz_event_log")).isEqualTo(1L);
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_method_log", Long.class)).isEqualTo(1L);
		final Map<String, Object> transaction = jdbcTemplate.queryForMap(
			"SELECT * FROM EVLG.trz_event_log WHERE org_event_id = ?", UUID_VALUE);
		assertThat(transaction)
			.containsEntry("TRZ_EVENT_ID", UUID_VALUE)
			.containsEntry("TRZ_TR_DT", "20260810")
			.containsEntry("TRZ_TR_TM", "12000012")
			.containsEntry("TRZ_SERVICE_CODE", "REPT")
			.containsEntry("SEQUENCE_NUMBER", "01")
			.containsEntry("HANDLER_SERVICE_CODE", "ANLY");
	}

	@Test
	void 거래_이벤트는_최초_진입_정보로_한_번만_준비한다() {
		final EventTrace trace = EventTrace.original(new EventId(ORIGINAL_EVENT_ID));
		adapter.saveOriginal(trace);
		final PrepareEventTransactionCommand command = PrepareEventTransactionCommand.builder()
			.trace(trace)
			.serviceCode(EventServiceCode.REPORTING)
			.eventName("PortfolioDataRequestedEvent")
			.startedAt(STARTED_AT)
			.build();

		adapter.saveTransaction(command);
		adapter.saveTransaction(command);

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_event_log", Long.class)).isEqualTo(1L);
		assertThat(jdbcTemplate.queryForMap("SELECT * FROM EVLG.trz_event_log"))
			.containsEntry("EVENT_NAME", "PortfolioDataRequestedEvent")
			.containsEntry("HANDLER_SERVICE_CODE", "REPT");
	}

	@Test
	void 원거래가_없으면_거래_이벤트를_준비할_수_없다() {
		final PrepareEventTransactionCommand command = PrepareEventTransactionCommand.builder()
			.trace(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)))
			.serviceCode(EventServiceCode.REPORTING)
			.eventName("ReportEmailRequestedEvent")
			.startedAt(STARTED_AT)
			.build();

		assertThatThrownBy(() -> adapter.saveTransaction(command))
			.isInstanceOf(EventLogException.class)
			.hasMessageContaining("원거래");
	}

	@Test
	void 동일한_트랜잭션의_메서드_호출_순번을_1씩_증가시킨다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		adapter.save(eventLog("first", 1));
		adapter.save(eventLog("second", 2));

		final var transactions = jdbcTemplate.queryForList("""
			SELECT * FROM EVLG.trz_method_log
			WHERE trz_event_id = ? AND sequence_number = ?
			ORDER BY method_sequence_number
			""", UUID_VALUE, "01");
		assertThat(transactions).hasSize(2);
		assertThat(transactions).extracting(row -> row.get("TRZ_TR_TM"))
			.containsOnly("12000012");
		assertThat(transactions).extracting(row -> row.get("METHOD_SEQUENCE_NUMBER"))
			.containsExactly("01", "02");
	}

	@Test
	void 실패_실행은_거래_로그와_실패_상세를_일대일로_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		final EventFailureDetail failure = EventFailureDetail.builder()
			.errorCode("TEST00001")
			.exceptionType(IllegalStateException.class.getName())
			.errorMessage("실행 실패")
			.stackTrace("stack trace")
			.build();

		adapter.save(EventExecutionLog.builder()
			.orgEventId(ORIGINAL_EVENT_ID)
			.trzEventId(TRANSACTION_EVENT_ID)
			.serviceCode(EventServiceCode.ANALYSIS)
			.eventName("collectData")
			.methodSignature("CollectService.collectData()")
			.methodSequenceNumber("01")
			.spanId(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"))
			.retryAttempt(0)
			.status(EventExecutionStatus.FAILED)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.failure(failure)
			.build());

		assertThat(method()).containsEntry("EXECUTION_STATUS", "FAILED");
		final Map<String, Object> savedFailure = jdbcTemplate.queryForMap(
			"""
				SELECT * FROM EVLG.error_trz_log
				WHERE trz_event_id = ? AND trz_tr_dt = ? AND trz_tr_tm = ?
				  AND sequence_number = ? AND method_sequence_number = ?
				""", UUID_VALUE, "20260810", "12000012", "01", "01");
		assertThat(savedFailure)
			.containsEntry("TRZ_EVENT_ID", UUID_VALUE)
			.containsEntry("TRZ_TR_DT", "20260810")
			.containsEntry("TRZ_TR_TM", "12000012")
			.containsEntry("SEQUENCE_NUMBER", "01")
			.containsEntry("METHOD_SEQUENCE_NUMBER", "01")
			.containsEntry("ERROR_CODE", "TEST00001")
			.containsEntry("EXCEPTION_TYPE", IllegalStateException.class.getName());
		assertThat(savedFailure.get("ERROR_MESSAGE")).asString().doesNotContain("실행 실패");
		assertThat(savedFailure.get("STACK_TRACE")).asString().doesNotContain("stack trace");
	}

	@Test
	void 성공_상태를_VARCHAR_제약조건에_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));

		adapter.save(eventLog("collect"));

		assertThat(method()).containsEntry("EXECUTION_STATUS", "SUCCESS");
	}

	@Test
	void 거래_UUID와_일시가_같은_오류_상세는_최초_한_건만_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		final EventFailureDetail failure = EventFailureDetail.builder()
			.errorCode("TEST00001")
			.exceptionType(IllegalStateException.class.getName())
			.errorMessage("동일한 실행 실패")
			.stackTrace("same stack trace")
			.build();

		adapter.save(failedEventLog(TRANSACTION_EVENT_ID, "firstFailure", failure));
		adapter.save(failedEventLog(NEXT_TRANSACTION_EVENT_ID, "secondFailure", failure));

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_event_log", Long.class)).isEqualTo(2L);
		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM EVLG.trz_method_log WHERE execution_status = 'FAILED'", Long.class)).isEqualTo(2L);
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.error_trz_log", Long.class)).isEqualTo(1L);
		assertThat(jdbcTemplate.queryForMap("SELECT * FROM EVLG.error_trz_log"))
			.containsEntry("SEQUENCE_NUMBER", "01");
	}

	@Test
	void 후속_거래는_원거래가_없으면_저장하지_않는다() {
		final EventExecutionLog transaction = eventLog("collect");

		assertThatThrownBy(() -> adapter.save(transaction))
			.isInstanceOf(EventLogException.class)
			.hasMessageContaining("원거래");

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.org_event_log", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_event_log", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM EVLG.trz_method_log", Long.class)).isZero();
	}

	@Test
	void 한_트랜잭션의_메서드_호출은_최대_99개까지_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		for (int sequence = 1; sequence <= 99; sequence++) {
			adapter.save(eventLog("method" + sequence, sequence));
		}

		assertThatThrownBy(() -> adapter.save(
			eventLog("method100", 100)))
			.isInstanceOf(EventLogException.class)
			.hasMessageContaining("메서드");
		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM EVLG.trz_method_log WHERE sequence_number = '01'", Long.class)).isEqualTo(99L);
	}

	private Map<String, Object> method() {
		return jdbcTemplate.queryForMap(
			"""
				SELECT * FROM EVLG.trz_method_log
				WHERE trz_event_id = ? AND trz_tr_dt = ? AND trz_tr_tm = ?
				  AND sequence_number = ? AND method_sequence_number = ?
				""", UUID_VALUE, "20260810", "12000012", "01", "01");
	}

	private EventExecutionLog eventLog(final String eventName) {
		return eventLog(eventName, 1);
	}

	private EventExecutionLog eventLog(final String eventName, final int sequence) {
		return EventExecutionLog.builder()
			.orgEventId(ORIGINAL_EVENT_ID)
			.trzEventId(TRANSACTION_EVENT_ID)
			.serviceCode(EventServiceCode.ANALYSIS)
			.eventName(eventName)
			.methodSignature(eventName + "()")
			.methodSequenceNumber("%02d".formatted(sequence))
			.spanId(UUID.nameUUIDFromBytes(eventName.getBytes()))
			.retryAttempt(0)
			.status(EventExecutionStatus.SUCCESS)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.build();
	}

	private EventExecutionLog failedEventLog(
		final String transactionEventId,
		final String eventName,
		final EventFailureDetail failure
	) {
		return EventExecutionLog.builder()
			.orgEventId(ORIGINAL_EVENT_ID)
			.trzEventId(transactionEventId)
			.serviceCode(EventServiceCode.ANALYSIS)
			.eventName(eventName)
			.methodSignature(eventName + "()")
			.methodSequenceNumber("01")
			.spanId(UUID.nameUUIDFromBytes(eventName.getBytes()))
			.retryAttempt(0)
			.status(EventExecutionStatus.FAILED)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.failure(failure)
			.build();
	}

	private long countByOriginalEventId(final String tableName) {
		return jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM " + tableName + " WHERE org_event_id = ?", Long.class, UUID_VALUE);
	}
}
