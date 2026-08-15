package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindCommissionCommand;
import kr.ai.tomas.trading.application.result.CommissionResult;

public interface BrokerCommissionPort {
	/**
	 * 증권사 API를 통해 계좌의 시장별 매매 수수료율을 조회합니다.
	 *
	 * @param command 수수료 조회에 필요한 정보
	 * @return 조회된 시장별 매매 수수료
	 */
	CommissionResult findCommission(FindCommissionCommand command);
}
