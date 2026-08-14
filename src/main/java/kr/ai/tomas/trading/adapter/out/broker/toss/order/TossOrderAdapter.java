package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossAccountScopedRequest;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderPort;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 토스증권 실제 주문과 비운영 모의 주문을 실행합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossOrderAdapter implements BrokerOrderPort {
	private final TossOrderClient client;
	private final TossBrokerAuthTokenProvider tokenProvider;
	private final OrderExecutionGuard executionGuard;

	@Override
	public BrokerOrderResult placeOrder(final BrokerOrderCommand command) {
		return executionGuard.execute(() -> placeActualOrder(command), () -> simulatedResult(command));
	}

	private BrokerOrderResult placeActualOrder(final BrokerOrderCommand command) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrderResponse response = client.placeOrder(
			new TossAccountScopedRequest(token.accessToken(), command.accountSequence()),
			TossOrderRequest.from(command));
		if (hasInvalidOrderResult(response)) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return new BrokerOrderResult(response.result().orderId());
	}

	private boolean hasInvalidOrderResult(final TossOrderResponse response) {
		return response.result() == null
			|| response.result().orderId() == null
			|| response.result().orderId().isBlank();
	}

	private BrokerOrderResult simulatedResult(final BrokerOrderCommand command) {
		final UUID id = UUID.nameUUIDFromBytes(command.clientOrderId().value().getBytes(StandardCharsets.UTF_8));
		return new BrokerOrderResult("SIM-" + id);
	}
}
