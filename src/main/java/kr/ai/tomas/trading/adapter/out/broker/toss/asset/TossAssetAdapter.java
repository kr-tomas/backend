package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAssetPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossAssetAdapter implements BrokerAssetPort {
	private final TossAssetClient tossAssetClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 인증 토큰을 준비하고 계좌의 보유 주식을 조회합니다.
	 *
	 * @param command 보유 주식 조회에 필요한 정보
	 * @return 보유 주식과 합산 평가 정보
	 */
	@Override
	public HoldingAssetsResult findHoldingAssets(
		final FindHoldingAssetsCommand command
	) {
		AuthTokenResult authToken = tossBrokerAuthTokenProvider.provider();
		TossHoldingAssetsResponse response = tossAssetClient.findHoldingAssets(new TossHoldingAssetsRequest(
			authToken.accessToken(), command.accountSequence(), command.symbol()));
		return response.toResult();
	}
}
