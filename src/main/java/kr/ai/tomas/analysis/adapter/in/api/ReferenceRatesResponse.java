package kr.ai.tomas.analysis.adapter.in.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.DefaultReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.EFFRReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.SOFRAIReferenceRateResult;

public record ReferenceRatesResponse(Map<String, ReferenceRateResponse> rates) {
	/**
	 * 타입별 기준금리 조회 결과를 API 응답으로 변환합니다.
	 *
	 * @param result 기준금리 조회 결과
	 * @return 기준금리 API 응답
	 */
	public static ReferenceRatesResponse from(final ReferenceRatesResult result) {
		final Map<String, ReferenceRateResponse> rates = result.rates().stream()
			.collect(Collectors.toMap(
				rate -> rate.type().name(),
				ReferenceRatesResponse::toResponse,
				(existing, replacement) -> replacement,
				LinkedHashMap::new
			));
		return new ReferenceRatesResponse(rates);
	}

	/**
	 * 기준금리 조회 결과의 하위 타입에 맞는 API 응답으로 변환합니다.
	 *
	 * @param rate 타입별 기준금리 조회 결과
	 * @return 타입별 기준금리 API 응답
	 */
	private static ReferenceRateResponse toResponse(
		final ReferenceRatesResult.ReferenceRateResult rate
	) {
		return switch (rate) {
			case EFFRReferenceRateResult effr -> EFFRReferenceRateResponse.from(effr);
			case SOFRAIReferenceRateResult sofrai -> SOFRAIReferenceRateResponse.from(sofrai);
			case DefaultReferenceRateResult defaultRate -> DefaultReferenceRateResponse.from(defaultRate);
		};
	}

	public sealed interface ReferenceRateResponse permits DefaultReferenceRateResponse,
		EFFRReferenceRateResponse, SOFRAIReferenceRateResponse {
	}

	public record DefaultReferenceRateResponse(
		LocalDate effectiveDate,
		BigDecimal percentRate,
		BigDecimal percentPercentile1,
		BigDecimal percentPercentile25,
		BigDecimal percentPercentile75,
		BigDecimal percentPercentile99,
		BigDecimal volumeInBillions
	) implements ReferenceRateResponse {
		/**
		 * 일반 기준금리 조회 결과를 API 응답으로 변환합니다.
		 *
		 * @param rate 일반 기준금리 조회 결과
		 * @return 일반 기준금리 API 응답
		 */
		private static DefaultReferenceRateResponse from(final DefaultReferenceRateResult rate) {
			return new DefaultReferenceRateResponse(rate.effectiveDate(), rate.percentRate(),
				rate.percentPercentile1(), rate.percentPercentile25(), rate.percentPercentile75(),
				rate.percentPercentile99(), rate.volumeInBillions());
		}
	}

	public record EFFRReferenceRateResponse(
		LocalDate effectiveDate,
		BigDecimal percentRate,
		BigDecimal percentPercentile1,
		BigDecimal percentPercentile25,
		BigDecimal percentPercentile75,
		BigDecimal percentPercentile99,
		BigDecimal volumeInBillions,
		BigDecimal targetRateFrom,
		BigDecimal targetRateTo
	) implements ReferenceRateResponse {
		/**
		 * EFFR 조회 결과를 API 응답으로 변환합니다.
		 *
		 * @param rate EFFR 조회 결과
		 * @return EFFR API 응답
		 */
		private static EFFRReferenceRateResponse from(final EFFRReferenceRateResult rate) {
			return new EFFRReferenceRateResponse(rate.effectiveDate(), rate.percentRate(),
				rate.percentPercentile1(), rate.percentPercentile25(), rate.percentPercentile75(),
				rate.percentPercentile99(), rate.volumeInBillions(), rate.targetRateFrom(),
				rate.targetRateTo());
		}
	}

	public record SOFRAIReferenceRateResponse(
		LocalDate effectiveDate,
		BigDecimal average30day,
		BigDecimal average90day,
		BigDecimal average180day,
		BigDecimal index
	) implements ReferenceRateResponse {
		/**
		 * SOFRAI 조회 결과를 API 응답으로 변환합니다.
		 *
		 * @param rate SOFRAI 조회 결과
		 * @return SOFRAI API 응답
		 */
		private static SOFRAIReferenceRateResponse from(final SOFRAIReferenceRateResult rate) {
			return new SOFRAIReferenceRateResponse(rate.effectiveDate(), rate.average30day(),
				rate.average90day(), rate.average180day(), rate.index());
		}
	}
}
