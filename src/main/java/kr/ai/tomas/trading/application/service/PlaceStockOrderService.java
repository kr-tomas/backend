package kr.ai.tomas.trading.application.service;

import java.time.Clock;
import java.time.Instant;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.in.PlaceStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerOrderPort;
import kr.ai.tomas.trading.application.port.out.OrderHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;
import kr.ai.tomas.trading.application.result.StockOrderResult;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문 이력을 준비한 뒤 증권사 주문을 실행하고 결과를 기록합니다. */
@UseCase
@RequiredArgsConstructor
public class PlaceStockOrderService implements PlaceStockOrderUseCase {
	private final BrokerOrderPort brokerOrderPort;
	private final OrderHistoryPort orderHistoryPort;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;
	private final ClientOrderIdGenerator clientOrderIdGenerator;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public StockOrderResult placeOrder(final PlaceStockOrderCommand command) {
		final EventTrace trace = eventTraceContext.current();
		final ClientOrderId clientOrderId = clientOrderIdGenerator.generate(command.broker());
		orderHistoryPort.prepare(prepare(command, trace, clientOrderId));
		try {
			final BrokerOrderResult brokerResult = brokerOrderPort.placeOrder(toBrokerCommand(command, clientOrderId));
			final Instant acceptedAt = Instant.now(clock);
			orderHistoryPort.complete(complete(clientOrderId, OrderRequestStatus.SUCCESS,
				brokerResult.brokerOrderId(), null, acceptedAt));
			return new StockOrderResult(trace.orgEventIdValue(), clientOrderId.value(),
				brokerResult.brokerOrderId(), OrderRequestStatus.SUCCESS, acceptedAt);
		} catch (final TradingException exception) {
			orderHistoryPort.complete(complete(clientOrderId, OrderRequestStatus.FAILED,
				null, exception.getCode(), Instant.now(clock)));
			throw exception;
		}
	}

	private RecordOrderHistoryCommand.Prepare prepare(
		final PlaceStockOrderCommand command,
		final EventTrace trace,
		final ClientOrderId clientOrderId
	) {
		return RecordOrderHistoryCommand.Prepare.builder()
			.clientOrderId(clientOrderId)
			.originalEventId(trace.orgEventId().objectId())
			.transactionDate(trace.orgEventId().transactionDate())
			.transactionTime(trace.orgEventId().transactionTime())
			.broker(command.broker().code())
			.accountNumber(command.accountNumber())
			.market(command.market())
			.symbol(command.symbol())
			.side(command.side())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.currency(command.currency())
			.build();
	}

	private BrokerOrderCommand toBrokerCommand(final PlaceStockOrderCommand command, final ClientOrderId clientOrderId) {
		return new BrokerOrderCommand(command.accountSequence(), command.symbol(), command.side(),
			command.orderType(), command.quantity(), command.price(), clientOrderId);
	}

	private RecordOrderHistoryCommand.Complete complete(
		final ClientOrderId clientOrderId,
		final OrderRequestStatus status,
		final String brokerOrderId,
		final String errorCode,
		final Instant completedAt
	) {
		return RecordOrderHistoryCommand.Complete.builder()
			.clientOrderId(clientOrderId)
			.status(status)
			.brokerOrderId(brokerOrderId)
			.errorCode(errorCode)
			.completedAt(completedAt)
			.build();
	}
}
