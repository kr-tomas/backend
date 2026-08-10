package kr.ai.tomas.analysis.application.port.in;

import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;

public interface FindReferenceRatesUseCase {
	/**
	 * 최신 미국 기준금리를 조회합니다.
	 *
	 * @return 최신 기준금리 조회 결과
	 */
	ReferenceRatesResult findReferenceRates();
}
