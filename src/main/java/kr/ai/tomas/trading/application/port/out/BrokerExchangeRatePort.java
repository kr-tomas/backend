package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindExchangeRateCommand;
import kr.ai.tomas.trading.application.result.ExchangeRateResult;

/** 증권사 환율 조회를 위한 Out Port입니다. */
public interface BrokerExchangeRatePort {

	/**
	 * 증권사 API로 환율을 조회합니다.
	 *
	 * @param command 환율 조회 조건
	 * @return 환율 조회 결과
	 */
	ExchangeRateResult findExchangeRate(FindExchangeRateCommand command);
}
