package kr.ai.tomas.analysis.adapter.out.referencerates.usa;

import kr.ai.tomas.analysis.application.port.out.ReferenceRatesPort;
import kr.ai.tomas.analysis.domain.DefaultReferenceRate;
import kr.ai.tomas.analysis.domain.EFFRReferenceRate;
import kr.ai.tomas.analysis.domain.ReferenceRate;
import kr.ai.tomas.analysis.domain.ReferenceRates;
import kr.ai.tomas.analysis.domain.SOFRAIReferenceRate;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class NewYorkFedReferenceRatesAdapter implements ReferenceRatesPort {
	private final NewYorkFedClient newYorkFedClient;

	/**
	 * 뉴욕 연준에서 최신 기준금리를 조회하여 도메인 객체로 변환합니다.
	 *
	 * @return 최신 기준금리
	 */
	@Override
	public ReferenceRates findReferenceRates() {
		final NewYorkFedReferenceRatesResponse response = newYorkFedClient.findReferenceRates();
		return new ReferenceRates(response.refRates().stream().map(this::toDomain).toList());
	}

	/**
	 * 뉴욕 연준 기준금리 타입에 맞는 도메인 객체로 변환합니다.
	 *
	 * @param rate 뉴욕 연준 개별 기준금리 응답
	 * @return 타입별 기준금리 도메인 객체
	 */
	private ReferenceRate toDomain(final NewYorkFedReferenceRatesResponse.ReferenceRate rate) {
		return switch (rate.type()) {
			case SOFRAI -> toSofraiReferenceRate(rate);
			case EFFR -> toEffrReferenceRate(rate);
			default -> toDefaultReferenceRate(rate);
		};
	}

	/**
	 * SOFRAI 응답을 기간별 SOFR 평균 및 지수 도메인 객체로 변환합니다.
	 *
	 * @param rate 뉴욕 연준 개별 기준금리 응답
	 * @return SOFRAI 기준금리
	 */
	private SOFRAIReferenceRate toSofraiReferenceRate(
		final NewYorkFedReferenceRatesResponse.ReferenceRate rate
	) {
		return SOFRAIReferenceRate.builder()
			.type(rate.type())
			.effectiveDate(rate.effectiveDate())
			.average30day(rate.average30day())
			.average90day(rate.average90day())
			.average180day(rate.average180day())
			.index(rate.index())
			.build();
	}

	/**
	 * EFFR 응답을 목표금리 범위가 포함된 도메인 객체로 변환합니다.
	 *
	 * @param rate 뉴욕 연준 개별 기준금리 응답
	 * @return EFFR 기준금리
	 */
	private EFFRReferenceRate toEffrReferenceRate(
		final NewYorkFedReferenceRatesResponse.ReferenceRate rate
	) {
		return EFFRReferenceRate.builder()
			.type(rate.type())
			.effectiveDate(rate.effectiveDate())
			.percentRate(rate.percentRate())
			.percentPercentile1(rate.percentPercentile1())
			.percentPercentile25(rate.percentPercentile25())
			.percentPercentile75(rate.percentPercentile75())
			.percentPercentile99(rate.percentPercentile99())
			.volumeInBillion(rate.volumeInBillions())
			.targetRateFrom(rate.targetRateFrom())
			.targetRateTo(rate.targetRateTo())
			.build();
	}

	/**
	 * 일반 기준금리 응답을 금리 분포 도메인 객체로 변환합니다.
	 *
	 * @param rate 뉴욕 연준 개별 기준금리 응답
	 * @return 일반 기준금리
	 */
	private DefaultReferenceRate toDefaultReferenceRate(
		final NewYorkFedReferenceRatesResponse.ReferenceRate rate
	) {
		return DefaultReferenceRate.builder()
			.type(rate.type())
			.effectiveDate(rate.effectiveDate())
			.percentRate(rate.percentRate())
			.percentPercentile1(rate.percentPercentile1())
			.percentPercentile25(rate.percentPercentile25())
			.percentPercentile75(rate.percentPercentile75())
			.percentPercentile99(rate.percentPercentile99())
			.volumeInBillion(rate.volumeInBillions())
			.build();
	}
}
