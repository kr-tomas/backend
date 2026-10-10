package kr.ai.tomas.infrastructure.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.DriverManager;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class DatabaseMigrationTest {
	@Test
	void 빈_DB에_기준선_마이그레이션을_적용한다() throws Exception {
		/* given */
		final String url = databaseUrl();
		final Flyway flyway = flyway(url);

		/* when */
		final var result = flyway.migrate();

		/* then */
		assertThat(result.migrationsExecuted).isOne();
		assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("1");
		try (var connection = DriverManager.getConnection(url, "sa", "");
			var statement = connection.createStatement();
			var resultSet = statement.executeQuery("SELECT COUNT(*) FROM ACCT.account")) {
			assertThat(resultSet.next()).isTrue();
			assertThat(resultSet.getInt(1)).isZero();
		}
	}

	@Test
	void 적용된_마이그레이션을_다시_실행하면_변경하지_않는다() {
		/* given */
		final Flyway flyway = flyway(databaseUrl());
		flyway.migrate();

		/* when */
		final var result = flyway.migrate();

		/* then */
		assertThat(result.migrationsExecuted).isZero();
	}

	private Flyway flyway(final String url) {
		return Flyway.configure()
			.dataSource(url, "sa", "")
			.locations("classpath:db/migration")
			.baselineOnMigrate(true)
			.baselineVersion("1")
			.load();
	}

	private String databaseUrl() {
		return "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
	}
}
