package kr.ai.tomas.analysis.application.service;

import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.port.out.ReferenceRatesPort;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.domain.ReferenceRates;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FindReferenceRatesService implements FindReferenceRatesUseCase {
	private final ReferenceRatesPort referenceRatesPort;

	/**
	 * 외부 포트를 통해 최신 기준금리를 조회하고 애플리케이션 결과로 변환합니다.
	 *
	 * @return 최신 기준금리 조회 결과
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.REQUIRED)
	public ReferenceRatesResult findReferenceRates() {
		final ReferenceRates referenceRates = referenceRatesPort.findReferenceRates();
		return ReferenceRatesResult.from(referenceRates);
	}
}
