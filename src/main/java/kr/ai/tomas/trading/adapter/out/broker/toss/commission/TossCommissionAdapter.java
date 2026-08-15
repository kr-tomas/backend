package kr.ai.tomas.trading.adapter.out.broker.toss.commission;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindCommissionCommand;
import kr.ai.tomas.trading.application.port.out.BrokerCommissionPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.CommissionResult;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossCommissionAdapter implements BrokerCommissionPort {
	private final TossCommissionClient tossCommissionClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 인증 토큰을 준비하고 계좌의 시장별 매매 수수료율을 조회합니다.
	 *
	 * @param command 수수료 조회에 필요한 정보
	 * @return 조회된 시장별 매매 수수료
	 */
	@Override
	public CommissionResult findCommission(
		final FindCommissionCommand command
	) {
		AuthTokenResult authToken = tossBrokerAuthTokenProvider.provider();
		TossCommissionResponse response = tossCommissionClient.findCommission(
			new TossCommissionRequest(authToken.accessToken(), command.accountSequence()));
		return response.toResult();
	}
}
