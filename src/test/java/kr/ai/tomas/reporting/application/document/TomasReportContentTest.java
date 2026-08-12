package kr.ai.tomas.reporting.application.document;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class TomasReportContentTest {
	private static final Logger log = LoggerFactory.getLogger(TomasReportContentTest.class);

	@Test
	void 모든_리포트의_최상단에_TOMAS_로고를_구성한다() {
		final String markdown = TomasReportContent.create()
			.heading1("시장 리포트", true)
			.toMarkdown();

		assertThat(markdown)
			.startsWith("![TOMAS](logo-tomas.png")
			.contains("height=56px", "margin=12px 0", "align=left", "# 시장 리포트");
		log.info("TOMAS report header verified. logoPath={}", TomasReportContent.LOGO_PATH);
	}

	@Test
	void H1에서_TOMAS_로고를_제외할_수_있다() {
		final String markdown = TomasReportContent.create()
			.heading1("로고 없는 리포트", false)
			.toMarkdown();

		assertThat(markdown)
			.startsWith("# 로고 없는 리포트")
			.contains("# 로고 없는 리포트")
			.doesNotContain(TomasReportContent.LOGO_PATH);
	}
}
