package kr.ai.tomas.reporting.markdown;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MarkdownHorizontalRuleTest {
	@Test
	void 수평선을_생성한다() {
		assertThat(MarkdownHorizontalRule.INSTANCE.toMarkdown()).isEqualTo("---");
	}
}
