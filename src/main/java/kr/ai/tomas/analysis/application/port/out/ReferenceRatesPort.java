package kr.ai.tomas.analysis.application.port.out;

import kr.ai.tomas.analysis.domain.ReferenceRates;

public interface ReferenceRatesPort {
	/**
	 * 외부 기준금리 제공처에서 최신 미국 기준금리를 조회합니다.
	 *
	 * @return 최신 기준금리
	 */
	ReferenceRates findReferenceRates();
}
