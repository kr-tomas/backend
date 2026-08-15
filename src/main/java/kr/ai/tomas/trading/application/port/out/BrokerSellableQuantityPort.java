package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindSellableQuantityCommand;
import kr.ai.tomas.trading.application.result.SellableQuantityResult;

public interface BrokerSellableQuantityPort {
	/**
	 * 증권사 API를 통해 계좌의 종목별 매도 가능 수량을 조회합니다.
	 *
	 * @param command 매도 가능 수량 조회에 필요한 정보
	 * @return 조회된 매도 가능 수량
	 */
	SellableQuantityResult findSellableQuantity(FindSellableQuantityCommand command);
}
