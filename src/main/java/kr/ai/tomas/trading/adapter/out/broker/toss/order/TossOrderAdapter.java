package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossAccountScopedRequest;
import kr.ai.tomas.trading.adapter.out.broker.toss.auth.TossBrokerAuthTokenProvider;
import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderCancellationCommand;
import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.port.out.BrokerOrderAmendmentPort;
import kr.ai.tomas.trading.application.port.out.BrokerOrderCancellationPort;
import kr.ai.tomas.trading.application.port.out.BrokerOrderPort;
import kr.ai.tomas.trading.application.port.out.BrokerOrderQueryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderCancellationResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;
import kr.ai.tomas.trading.application.result.AuthTokenResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 토스증권 실제 주문과 비운영 모의 주문을 실행합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class TossOrderAdapter
	implements BrokerOrderPort, BrokerOrderAmendmentPort, BrokerOrderCancellationPort, BrokerOrderQueryPort {
	private final TossOrderClient client;
	private final TossBrokerAuthTokenProvider tokenProvider;
	private final OrderExecutionGuard executionGuard;

	@Override
	public BrokerOrderQueryResult.Orders findOrders(final FindStockOrderCommand.Orders command) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrdersResponse response = client.findOrders(
			new TossAccountScopedRequest(token.accessToken(), command.accountSequence()), command);
		if (response.result() == null) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return response.result().toResult();
	}

	@Override
	public BrokerOrderQueryResult.Order findOrder(final FindStockOrderCommand.Order command) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrderDetailsResponse response = client.findOrderForQuery(
			new TossAccountScopedRequest(token.accessToken(), command.accountSequence()), command.brokerOrderId());
		if (response.result() == null) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return response.result().toQueryResult();
	}

	@Override
	public BrokerOrderResult placeOrder(final BrokerOrderCommand command) {
		return executionGuard.execute(() -> placeActualOrder(command), () -> simulatedResult(command));
	}

	@Override
	public BrokerOrderDetails findOrder(final int accountSequence, final String originalOrderId) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrderDetailsResponse response = client.findOrder(
			new TossAccountScopedRequest(token.accessToken(), accountSequence), originalOrderId);
		if (response.result() == null) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return response.result().toDetails();
	}

	@Override
	public BrokerOrderAmendmentResult amendOrder(final BrokerOrderAmendmentCommand command) {
		return executionGuard.execute(() -> amendActualOrder(command), () -> simulatedAmendment(command));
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

	private BrokerOrderAmendmentResult amendActualOrder(final BrokerOrderAmendmentCommand command) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrderAmendmentResponse response = client.amendOrder(
			new TossAccountScopedRequest(token.accessToken(), command.accountSequence()),
			command.originalOrderId(), TossOrderAmendmentRequest.from(command));
		if (hasInvalidAmendmentResult(response)) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return new BrokerOrderAmendmentResult(response.result().orderId());
	}

	private boolean hasInvalidAmendmentResult(final TossOrderAmendmentResponse response) {
		return response.result() == null
			|| response.result().orderId() == null
			|| response.result().orderId().isBlank();
	}

	private BrokerOrderAmendmentResult simulatedAmendment(final BrokerOrderAmendmentCommand command) {
		final UUID id = UUID.nameUUIDFromBytes(command.originalOrderId().getBytes(StandardCharsets.UTF_8));
		return new BrokerOrderAmendmentResult("SIM-" + id);
	}

	@Override
	public BrokerOrderCancellationResult cancelOrder(final BrokerOrderCancellationCommand command) {
		return executionGuard.execute(() -> cancelActualOrder(command), () -> simulatedCancellation(command));
	}

	private BrokerOrderCancellationResult cancelActualOrder(final BrokerOrderCancellationCommand command) {
		final AuthTokenResult token = tokenProvider.provider();
		final TossOrderCancellationResponse response = client.cancelOrder(
			new TossAccountScopedRequest(token.accessToken(), command.accountSequence()),
			command.originalOrderId(), TossOrderCancellationRequest.from(command));
		if (hasInvalidCancellationResult(response)) {
			throw new TradingException(TradingErrorCode.TOSS_API_RESPONSE_INVALID);
		}
		return new BrokerOrderCancellationResult(response.result().orderId());
	}

	private boolean hasInvalidCancellationResult(final TossOrderCancellationResponse response) {
		return response.result() == null
			|| response.result().orderId() == null
			|| response.result().orderId().isBlank();
	}

	private BrokerOrderCancellationResult simulatedCancellation(final BrokerOrderCancellationCommand command) {
		final UUID id = UUID.nameUUIDFromBytes(command.originalOrderId().getBytes(StandardCharsets.UTF_8));
		return new BrokerOrderCancellationResult("SIM-" + id);
	}
}
