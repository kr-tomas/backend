package kr.ai.tomas.reporting.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

class ReportIdTest {
	/** 거시경제와 증권 계좌 리포트 ID를 PDF 파일명으로 변환하는지 검증합니다. */
	@ParameterizedTest
	@ValueSource(strings = {"20260812-macroeconomic-report", "20260812-120000-TOSS-1234567890"})
	void 리포트_ID를_PDF_파일명으로_변환한다(final String value) {
		assertThat(new ReportId(" " + value + " ").toPdfFileName()).isEqualTo(value + ".pdf");
	}

	/** 비어 있는 리포트 ID를 허용하지 않는지 검증합니다. */
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" "})
	void 비어_있는_리포트_ID는_예외가_발생한다(final String value) {
		assertThatThrownBy(() -> new ReportId(value))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00023");
	}

	/** 경로나 지나치게 긴 값을 포함하는 리포트 ID를 허용하지 않는지 검증합니다. */
	@Test
	void 안전하지_않은_리포트_ID는_예외가_발생한다() {
		assertThatThrownBy(() -> new ReportId("../report"))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00024");
		assertThatThrownBy(() -> new ReportId("a".repeat(201)))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00024");
		assertThatThrownBy(() -> new ReportId(".."))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00024");
		assertThatThrownBy(() -> new ReportId("."))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00024");
	}
}
