package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.result.BrokerAccountResult;

@UseCase
public interface BrokerAccountPort {
	BrokerAccountResult findAccounts(final FindAccountsCommand command);
}