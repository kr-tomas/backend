package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.TradingAdviceCommand;
import kr.ai.tomas.trading.domain.type.TradingAction;

/** AI 에이전트에게 종목별 매매 판단을 요청합니다. */
public interface TradingAdvisorPort {
	/**
	 * 종목 시세와 거시경제 지표를 근거로 매매 판단을 요청합니다.
	 *
	 * @param command 매매 판단 근거
	 * @return 에이전트가 내린 매매 판단
	 */
	TradingAction advise(TradingAdviceCommand command);
}
