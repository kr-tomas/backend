package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.FindSellableQuantityCommand;
import kr.ai.tomas.trading.application.port.out.BrokerSellableQuantityPort;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.application.result.SellableQuantityResult;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossSellableQuantityAdapter implements BrokerSellableQuantityPort {
	private final TossSellableQuantityClient tossSellableQuantityClient;
	private final TossBrokerAuthTokenProvider tossBrokerAuthTokenProvider;

	/**
	 * 토스증권 인증 토큰을 준비하고 계좌의 종목별 매도 가능 수량을 조회합니다.
	 *
	 * @param command 매도 가능 수량 조회에 필요한 정보
	 * @return 조회된 매도 가능 수량
	 */
	@Override
	public SellableQuantityResult findSellableQuantity(
		final FindSellableQuantityCommand command
	) {
		AuthTokenResult authToken = tossBrokerAuthTokenProvider.provider();
		TossSellableQuantityResponse response = tossSellableQuantityClient.findSellableQuantity(
			new TossSellableQuantityRequest(authToken.accessToken(), command.accountSequence(), command.symbol()));
		return response.toResult(command.symbol());
	}
}
