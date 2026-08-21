package kr.ai.tomas.trading.application.port.in;

import java.util.List;

import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.result.AutoTradingResult;

/** 보유 종목을 AI 에이전트 판단에 따라 자동으로 매매합니다. */
public interface ExecuteAutoTradingUseCase {
	/**
	 * 보유 종목별로 매매 판단을 받아 매수·매도 주문을 실행합니다.
	 *
	 * @param command 자동매매 실행 조건
	 * @return 종목별 자동매매 처리 결과
	 */
	List<AutoTradingResult> executeAutoTrading(ExecuteAutoTradingCommand command);
}
