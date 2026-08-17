package kr.ai.tomas.trading.application.service;

import java.time.Clock;
import java.time.Instant;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.BrokerOrderCancellationCommand;
import kr.ai.tomas.trading.application.command.CancelStockOrderCommand;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.in.CancelStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerOrderCancellationPort;
import kr.ai.tomas.trading.application.port.out.OrderCancellationHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderCancellationResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.StockOrderCancellationResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문 취소 이력을 준비한 뒤 증권사 취소를 실행하고 결과를 기록합니다. */
@UseCase
@RequiredArgsConstructor
public class CancelStockOrderService implements CancelStockOrderUseCase {
	private final BrokerOrderCancellationPort cancellationPort;
	private final OrderCancellationHistoryPort historyPort;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public StockOrderCancellationResult cancelOrder(final CancelStockOrderCommand command) {
		final EventTrace trace = eventTraceContext.current();
		historyPort.prepare(prepare(command, trace));
		try {
			validateCancellableOrder(command);
			final BrokerOrderCancellationResult brokerResult = cancellationPort.cancelOrder(toBrokerCommand(command));
			final Instant acceptedAt = Instant.now(clock);
			historyPort.complete(complete(command.originalOrderId(), OrderRequestStatus.SUCCESS,
				brokerResult.cancelledOrderId(), null, acceptedAt));
			return new StockOrderCancellationResult(trace.orgEventIdValue(), command.originalOrderId(),
				brokerResult.cancelledOrderId(), OrderRequestStatus.SUCCESS, acceptedAt);
		} catch (final TradingException exception) {
			historyPort.complete(complete(command.originalOrderId(), OrderRequestStatus.FAILED,
				null, exception.getCode(), Instant.now(clock)));
			throw exception;
		}
	}

	private void validateCancellableOrder(final CancelStockOrderCommand command) {
		final BrokerOrderDetails originalOrder = cancellationPort.findOrder(
			command.accountSequence(), command.originalOrderId());
		if (!originalOrder.canCancel(command.quantity())) {
			throw new TradingException(TradingErrorCode.ORDER_CANCELLATION_NOT_ALLOWED);
		}
	}

	private RecordOrderHistoryCommand.PrepareCancellation prepare(
		final CancelStockOrderCommand command,
		final EventTrace trace
	) {
		return RecordOrderHistoryCommand.PrepareCancellation.builder()
			.originalBrokerOrderId(command.originalOrderId())
			.originalEventId(trace.orgEventId().objectId())
			.transactionDate(trace.orgEventId().transactionDate())
			.transactionTime(trace.orgEventId().transactionTime())
			.accountSequence(command.accountSequence())
			.quantity(command.quantity())
			.build();
	}

	private BrokerOrderCancellationCommand toBrokerCommand(final CancelStockOrderCommand command) {
		return new BrokerOrderCancellationCommand(
			command.accountSequence(), command.originalOrderId(), command.quantity());
	}

	private RecordOrderHistoryCommand.CompleteCancellation complete(
		final String originalBrokerOrderId,
		final OrderRequestStatus status,
		final String cancelledOrderId,
		final String errorCode,
		final Instant completedAt
	) {
		return RecordOrderHistoryCommand.CompleteCancellation.builder()
			.originalBrokerOrderId(originalBrokerOrderId)
			.status(status)
			.cancelledBrokerOrderId(cancelledOrderId)
			.errorCode(errorCode)
			.completedAt(completedAt)
			.build();
	}
}
