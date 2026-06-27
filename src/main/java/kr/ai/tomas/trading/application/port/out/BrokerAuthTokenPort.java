package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;

@UseCase
public interface BrokerAuthTokenPort {
	AuthTokenResult issue(IssueAuthTokenCommand command);
}