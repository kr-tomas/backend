package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.trading.application.command.IssueAuthTokenCommand;
import kr.ai.tomas.trading.application.result.AuthTokenResult;

@UseCase
public interface BrokerAuthTokenPort {
	/**
	 * 브로커에 인증 토큰 발급을 요청합니다.
	 *
	 * @param command 토큰 발급에 필요한 인증 정보
	 * @return 발급된 인증 토큰
	 */
	AuthTokenResult issue(IssueAuthTokenCommand command);
}