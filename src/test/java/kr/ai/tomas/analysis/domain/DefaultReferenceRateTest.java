package kr.ai.tomas.analysis.domain;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class DefaultReferenceRateTest {
	/**
	 * SuperBuilder가 부모와 자식 클래스의 모든 필드를 설정하는지 검증합니다.
	 */
	@Test
	void 부모와_자식의_모든_필드로_기준금리를_생성한다() {
		/* given */
		final LocalDate effectiveDate = LocalDate.parse("2026-08-06");
		final BigDecimal percentRate = new BigDecimal("3.65");
		log.info("Testing reference rate super builder. type={}, effectiveDate={}, percentRate={}",
			ReferenceRateType.SOFR, effectiveDate, percentRate);

		/* when */
		final DefaultReferenceRate referenceRate = DefaultReferenceRate.builder()
			.type(ReferenceRateType.SOFR)
			.effectiveDate(effectiveDate)
			.percentRate(percentRate)
			.percentPercentile1(new BigDecimal("3.61"))
			.percentPercentile25(new BigDecimal("3.63"))
			.percentPercentile75(new BigDecimal("3.70"))
			.percentPercentile99(new BigDecimal("3.73"))
			.volumeInBillion(new BigDecimal("3055"))
			.build();
		log.info("Reference rate created. type={}, effectiveDate={}, percentRate={}, volumeInBillion={}",
			referenceRate.getType(), referenceRate.getEffectiveDate(), referenceRate.getPercentRate(),
			referenceRate.getVolumeInBillion());

		/* then */
		assertThat(referenceRate.getType()).isEqualTo(ReferenceRateType.SOFR);
		assertThat(referenceRate.getEffectiveDate()).isEqualTo(effectiveDate);
		assertThat(referenceRate.getPercentRate()).isEqualByComparingTo(percentRate);
		assertThat(referenceRate.getVolumeInBillion()).isEqualByComparingTo("3055");
	}

	/**
	 * 유형별 기준금리 레코드가 자신의 필드를 보존하는지 검증합니다.
	 */
	@Test
	void 유형별_기준금리를_생성한다() {
		/* given */
		final LocalDate effectiveDate = LocalDate.parse("2026-08-06");
		log.info("Testing specialized reference rates. effectiveDate={}", effectiveDate);

		/* when */
		final EFFRReferenceRate effr = EFFRReferenceRate.builder()
			.type(ReferenceRateType.EFFR)
			.effectiveDate(effectiveDate)
			.percentRate(new BigDecimal("3.63"))
			.percentPercentile1(new BigDecimal("3.60"))
			.percentPercentile25(new BigDecimal("3.62"))
			.percentPercentile75(new BigDecimal("3.63"))
			.percentPercentile99(new BigDecimal("3.65"))
			.volumeInBillion(new BigDecimal("113"))
			.targetRateFrom(new BigDecimal("3.50"))
			.targetRateTo(new BigDecimal("3.75"))
			.build();
		final SOFRAIReferenceRate sofrai = SOFRAIReferenceRate.builder()
			.type(ReferenceRateType.SOFRAI)
			.effectiveDate(effectiveDate)
			.average30day(new BigDecimal("3.62347"))
			.average90day(new BigDecimal("3.62810"))
			.average180day(new BigDecimal("3.66300"))
			.index(new BigDecimal("1.25388891"))
			.build();
		log.info("Specialized reference rates created. effrRate={}, sofraiIndex={}",
			effr.getPercentRate(), sofrai.getIndex());

		/* then */
		assertThat(effr.getType()).isEqualTo(ReferenceRateType.EFFR);
		assertThat(effr.getPercentRate()).isEqualByComparingTo("3.63");
		assertThat(sofrai.getType()).isEqualTo(ReferenceRateType.SOFRAI);
		assertThat(sofrai.getIndex()).isEqualByComparingTo("1.25388891");
	}
}
