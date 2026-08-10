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
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;
import kr.ai.tomas.eventlog.domain.EventFailureDetail;
import kr.ai.tomas.eventlog.domain.exception.EventLogException;

@Transactional
@SpringBootTest
class EventExecutionLogPersistenceAdapterTest {
	private static final Instant STARTED_AT = Instant.parse("2026-08-10T03:00:00Z");
	private static final Instant COMPLETED_AT = Instant.parse("2026-08-10T03:00:01Z");
	private static final String UUID_VALUE = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
	private static final UUID ORIGINAL_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
	private static final String ORIGINAL_EVENT_ID = "2026081012000012REPT" + UUID_VALUE + "00";
	private static final String TRANSACTION_EVENT_ID = "2026081012000012REPT" + UUID_VALUE + "01";

	@Autowired
	EventExecutionLogPersistenceAdapter adapter;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM error_trz_log");
		jdbcTemplate.update("DELETE FROM trz_event_log");
		jdbcTemplate.update("DELETE FROM org_event_log");
	}

	@Test
	void 시퀀스_00은_원거래_로그만_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));

		final Map<String, Object> original = jdbcTemplate.queryForMap(
			"SELECT * FROM org_event_log WHERE org_event_id = ?", ORIGINAL_ID);
		assertThat(original)
			.containsEntry("TR_DT", "20260810")
			.containsEntry("TR_TM", "12000012")
			.containsEntry("SERVICE_CODE", "REPT")
			.containsEntry("SEQUENCE_NUMBER", "00");
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM trz_event_log", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM error_trz_log", Long.class)).isZero();
	}

	@Test
	void 동일한_원본의_모든_이벤트를_일대다로_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		adapter.save(eventLog(TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "collect"));

		assertThat(count("org_event_log", "org_event_id", ORIGINAL_ID)).isEqualTo(1L);
		assertThat(count("trz_event_log", "org_event_id", ORIGINAL_ID)).isEqualTo(1L);
		final Map<String, Object> transaction = jdbcTemplate.queryForMap(
			"SELECT * FROM trz_event_log WHERE org_event_id = ?", ORIGINAL_ID);
		assertThat(transaction)
			.containsEntry("TRZ_EVENT_ID", ORIGINAL_ID)
			.containsEntry("TRZ_TR_DT", "20260810")
			.containsEntry("TRZ_TR_TM", "12000012")
			.containsEntry("TRZ_SERVICE_CODE", "REPT")
			.containsEntry("SEQUENCE_NUMBER", "01")
			.containsEntry("METHOD_SEQUENCE_NUMBER", "01");
	}

	@Test
	void 동일한_트랜잭션의_메서드_호출_순번을_1씩_증가시킨다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		adapter.save(eventLog(TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "first"));
		adapter.save(eventLog(TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "second"));

		final var transactions = jdbcTemplate.queryForList("""
			SELECT * FROM trz_event_log
			WHERE trz_event_id = ? AND sequence_number = ?
			ORDER BY method_sequence_number
			""", ORIGINAL_ID, "01");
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
			.status(EventExecutionStatus.FAILED)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.failure(failure)
			.build());

		assertThat(transaction()).containsEntry("EXECUTION_STATUS", "FAILED");
		final Map<String, Object> savedFailure = jdbcTemplate.queryForMap(
			"""
				SELECT * FROM error_trz_log
				WHERE trz_event_id = ? AND trz_tr_dt = ? AND trz_tr_tm = ?
				  AND sequence_number = ? AND method_sequence_number = ?
				""", ORIGINAL_ID, "20260810", "12000012", "01", "01");
		assertThat(savedFailure)
			.containsEntry("TRZ_EVENT_ID", ORIGINAL_ID)
			.containsEntry("TRZ_TR_DT", "20260810")
			.containsEntry("TRZ_TR_TM", "12000012")
			.containsEntry("SEQUENCE_NUMBER", "01")
			.containsEntry("METHOD_SEQUENCE_NUMBER", "01")
			.containsEntry("ERROR_CODE", "TEST00001")
			.containsEntry("EXCEPTION_TYPE", IllegalStateException.class.getName())
			.containsEntry("ERROR_MESSAGE", "실행 실패");
		assertThat(savedFailure.get("STACK_TRACE").toString()).isEqualTo("stack trace");
	}

	@Test
	void 후속_거래는_원거래가_없으면_저장하지_않는다() {
		final EventExecutionLog transaction = eventLog(
			TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "collect");

		assertThatThrownBy(() -> adapter.save(transaction))
			.isInstanceOf(EventLogException.class)
			.hasMessageContaining("원거래");

		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM org_event_log", Long.class)).isZero();
		assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM trz_event_log", Long.class)).isZero();
	}

	@Test
	void 한_트랜잭션의_메서드_호출은_최대_99개까지_저장한다() {
		adapter.saveOriginal(EventTrace.original(new EventId(ORIGINAL_EVENT_ID)));
		for (int sequence = 1; sequence <= 99; sequence++) {
			adapter.save(eventLog(TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "method" + sequence));
		}

		assertThatThrownBy(() -> adapter.save(
			eventLog(TRANSACTION_EVENT_ID, EventServiceCode.ANALYSIS, "method100")))
			.isInstanceOf(EventLogException.class)
			.hasFieldOrPropertyWithValue("code", "EVLG00002");
		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM trz_event_log WHERE sequence_number = '01'", Long.class)).isEqualTo(99L);
	}

	private Map<String, Object> transaction() {
		return jdbcTemplate.queryForMap(
			"""
				SELECT * FROM trz_event_log
				WHERE trz_event_id = ? AND trz_tr_dt = ? AND trz_tr_tm = ?
				  AND sequence_number = ? AND method_sequence_number = ?
				""", ORIGINAL_ID, "20260810", "12000012", "01", "01");
	}

	private EventExecutionLog eventLog(
		final String transactionEventId,
		final EventServiceCode serviceCode,
		final String eventName
	) {
		return EventExecutionLog.builder()
			.orgEventId(ORIGINAL_EVENT_ID)
			.trzEventId(transactionEventId)
			.serviceCode(serviceCode)
			.eventName(eventName)
			.methodSignature(eventName + "()")
			.status(EventExecutionStatus.SUCCESS)
			.startedAt(STARTED_AT)
			.completedAt(COMPLETED_AT)
			.elapsedMilliseconds(1000L)
			.build();
	}

	private long count(final String tableName, final String columnName, final UUID id) {
		return jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM " + tableName + " WHERE " + columnName + " = ?", Long.class, id);
	}
}
