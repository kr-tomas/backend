package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;

public interface FindAccountsUseCase {
	/**
	 * 지정한 브로커에서 사용 가능한 계좌 목록을 조회합니다.
	 *
	 * @param command 계좌 조회에 필요한 정보
	 * @return 조회된 브로커 계좌 목록
	 */
	BrokerAccountsResult findAccounts(FindAccountsCommand command);
}
