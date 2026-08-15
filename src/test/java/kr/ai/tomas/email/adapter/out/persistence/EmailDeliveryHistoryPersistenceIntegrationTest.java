package kr.ai.tomas.email.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.email.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.email.domain.EmailDeliveryStatus;
import kr.ai.tomas.email.domain.MaskedEmailAddress;

@Transactional
@SpringBootTest
class EmailDeliveryHistoryPersistenceIntegrationTest {
	private static final Logger log =
		LoggerFactory.getLogger(EmailDeliveryHistoryPersistenceIntegrationTest.class);
	private static final String COMPACT_ORG_EVENT_ID = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
	private static final UUID ORG_EVENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

	@Autowired
	EmailDeliveryHistoryPersistenceAdapter adapter;
	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM EMAL.email_delivery_history");
	}

	@Test
	void 준비중_이력을_INSERT하고_성공_상태로_UPDATE한다() {
		adapter.save(command(EmailDeliveryStatus.PREPARING, null));

		final Map<String, Object> preparing = history();
		assertThat(preparing)
			.containsEntry("ORG_EVENT_ID", COMPACT_ORG_EVENT_ID)
			.containsEntry("DELIVERY_STATUS", "PREPARING")
			.containsEntry("COMPLETED_AT", null);
		assertThat(preparing.get("MASKED_LOCAL_PART")).asString().doesNotContain("cust****");
		assertThat(preparing.get("EMAIL_DOMAIN")).asString().doesNotContain("example.com");
		assertThat(preparing.get("CREATED_AT")).isNotNull();
		assertThat(preparing.get("UPDATED_AT")).isNotNull();

		adapter.save(command(EmailDeliveryStatus.SUCCESS, Instant.parse("2026-08-12T00:00:00Z")));

		final Map<String, Object> completed = history();
		assertThat(completed).containsEntry("DELIVERY_STATUS", "SUCCESS");
		assertThat(completed.get("COMPLETED_AT")).isNotNull();
		assertThat(completed.get("CREATED_AT")).isEqualTo(preparing.get("CREATED_AT"));
		assertThat(completed.get("UPDATED_AT")).isNotNull();
		assertThat(jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM EMAL.email_delivery_history", Long.class)).isEqualTo(1L);
		log.info("Email delivery history state updated. orgEventId={}, status={}",
			ORG_EVENT_ID, completed.get("DELIVERY_STATUS"));
	}

	private RecordEmailDeliveryCommand command(
		final EmailDeliveryStatus status,
		final Instant completedAt
	) {
		return RecordEmailDeliveryCommand.builder()
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260812")
			.transactionTime("01164619")
			.recipient(new MaskedEmailAddress("cust****", "example.com"))
			.status(status)
			.completedAt(completedAt)
			.build();
	}

	private Map<String, Object> history() {
		return jdbcTemplate.queryForMap("""
			SELECT * FROM EMAL.email_delivery_history
			WHERE org_event_id = ? AND tr_dt = ? AND tr_tm = ?
			""", COMPACT_ORG_EVENT_ID, "20260812", "01164619");
	}
}
