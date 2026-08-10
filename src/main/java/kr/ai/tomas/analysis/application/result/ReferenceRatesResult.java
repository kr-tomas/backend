package kr.ai.tomas.analysis.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import kr.ai.tomas.analysis.domain.DefaultReferenceRate;
import kr.ai.tomas.analysis.domain.EFFRReferenceRate;
import kr.ai.tomas.analysis.domain.ReferenceRate;
import kr.ai.tomas.analysis.domain.ReferenceRates;
import kr.ai.tomas.analysis.domain.SOFRAIReferenceRate;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.Builder;

public record ReferenceRatesResult(List<ReferenceRateResult> rates) {
	/**
	 * 기준금리 도메인 객체를 타입별 애플리케이션 조회 결과로 변환합니다.
	 *
	 * @param referenceRates 기준금리 도메인 객체
	 * @return 기준금리 조회 결과
	 */
	public static ReferenceRatesResult from(final ReferenceRates referenceRates) {
		return new ReferenceRatesResult(referenceRates.rates().stream()
			.map(ReferenceRatesResult::toResult)
			.toList());
	}

	/**
	 * 기준금리 하위 타입에 맞는 조회 결과로 변환합니다.
	 *
	 * @param rate 기준금리 도메인 객체
	 * @return 타입별 기준금리 조회 결과
	 */
	private static ReferenceRateResult toResult(final ReferenceRate rate) {
		if (rate instanceof EFFRReferenceRate effr) {
			return EFFRReferenceRateResult.from(effr);
		}
		if (rate instanceof SOFRAIReferenceRate sofrai) {
			return SOFRAIReferenceRateResult.from(sofrai);
		}
		return DefaultReferenceRateResult.from((DefaultReferenceRate)rate);
	}

	public sealed interface ReferenceRateResult permits DefaultReferenceRateResult,
		EFFRReferenceRateResult, SOFRAIReferenceRateResult {
		/**
		 * 기준금리 타입을 반환합니다.
		 *
		 * @return 기준금리 타입
		 */
		ReferenceRateType type();

		/**
		 * 기준금리 적용일을 반환합니다.
		 *
		 * @return 기준금리 적용일
		 */
		LocalDate effectiveDate();
	}

	@Builder
	public record DefaultReferenceRateResult(
		ReferenceRateType type,
		LocalDate effectiveDate,
		BigDecimal percentRate,
		BigDecimal percentPercentile1,
		BigDecimal percentPercentile25,
		BigDecimal percentPercentile75,
		BigDecimal percentPercentile99,
		BigDecimal volumeInBillions
	) implements ReferenceRateResult {
		/**
		 * 일반 기준금리 도메인 객체를 조회 결과로 변환합니다.
		 *
		 * @param rate 일반 기준금리
		 * @return 일반 기준금리 조회 결과
		 */
		private static DefaultReferenceRateResult from(final DefaultReferenceRate rate) {
			return DefaultReferenceRateResult.builder()
				.type(rate.getType())
				.effectiveDate(rate.getEffectiveDate())
				.percentRate(rate.getPercentRate())
				.percentPercentile1(rate.getPercentPercentile1())
				.percentPercentile25(rate.getPercentPercentile25())
				.percentPercentile75(rate.getPercentPercentile75())
				.percentPercentile99(rate.getPercentPercentile99())
				.volumeInBillions(rate.getVolumeInBillion())
				.build();
		}
	}

	@Builder
	public record EFFRReferenceRateResult(
		ReferenceRateType type,
		LocalDate effectiveDate,
		BigDecimal percentRate,
		BigDecimal percentPercentile1,
		BigDecimal percentPercentile25,
		BigDecimal percentPercentile75,
		BigDecimal percentPercentile99,
		BigDecimal volumeInBillions,
		BigDecimal targetRateFrom,
		BigDecimal targetRateTo
	) implements ReferenceRateResult {
		/**
		 * EFFR 도메인 객체를 조회 결과로 변환합니다.
		 *
		 * @param rate EFFR 기준금리
		 * @return EFFR 조회 결과
		 */
		private static EFFRReferenceRateResult from(final EFFRReferenceRate rate) {
			return EFFRReferenceRateResult.builder()
				.type(rate.getType())
				.effectiveDate(rate.getEffectiveDate())
				.percentRate(rate.getPercentRate())
				.percentPercentile1(rate.getPercentPercentile1())
				.percentPercentile25(rate.getPercentPercentile25())
				.percentPercentile75(rate.getPercentPercentile75())
				.percentPercentile99(rate.getPercentPercentile99())
				.volumeInBillions(rate.getVolumeInBillion())
				.targetRateFrom(rate.getTargetRateFrom())
				.targetRateTo(rate.getTargetRateTo())
				.build();
		}
	}

	@Builder
	public record SOFRAIReferenceRateResult(
		ReferenceRateType type,
		LocalDate effectiveDate,
		BigDecimal average30day,
		BigDecimal average90day,
		BigDecimal average180day,
		BigDecimal index
	) implements ReferenceRateResult {
		/**
		 * SOFRAI 도메인 객체를 조회 결과로 변환합니다.
		 *
		 * @param rate SOFRAI 기준금리
		 * @return SOFRAI 조회 결과
		 */
		private static SOFRAIReferenceRateResult from(final SOFRAIReferenceRate rate) {
			return SOFRAIReferenceRateResult.builder()
				.type(rate.getType())
				.effectiveDate(rate.getEffectiveDate())
				.average30day(rate.getAverage30day())
				.average90day(rate.getAverage90day())
				.average180day(rate.getAverage180day())
				.index(rate.getIndex())
				.build();
		}
	}
}
