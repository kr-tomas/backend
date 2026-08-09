package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.result.BrokerAccountResult;

@UseCase
public interface BrokerAccountPort {
	/**
	 * 브로커에서 계좌 정보를 조회합니다.
	 *
	 * @param command 계좌 조회에 필요한 정보
	 * @return 조회된 브로커 계좌 정보
	 */
	BrokerAccountResult findAccounts(final FindAccountsCommand command);
}