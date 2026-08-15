package kr.ai.tomas.reporting.config;

import static org.assertj.core.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class MacroeconomicReportSchedulePropertiesTest {
	@Test
	void 수신자_설정은_빈_값을_제거하고_공백을_정리한다() {
		final var properties = new MacroeconomicReportScheduleProperties(
			Arrays.asList(" first@example.com ", "", null, "second@example.com"));

		assertThat(properties.recipients()).containsExactly("first@example.com", "second@example.com");
	}

	@Test
	void 수신자_설정이_없으면_빈_목록을_사용한다() {
		assertThat(new MacroeconomicReportScheduleProperties(null).recipients()).isEqualTo(List.of());
	}
}
