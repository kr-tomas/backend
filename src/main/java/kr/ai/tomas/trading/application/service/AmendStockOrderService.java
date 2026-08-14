package kr.ai.tomas.trading.application.service;

import java.time.Clock;
import java.time.Instant;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;
import kr.ai.tomas.trading.application.command.RecordOrderAmendmentCommand;
import kr.ai.tomas.trading.application.port.in.AmendStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerOrderAmendmentPort;
import kr.ai.tomas.trading.application.port.out.OrderAmendmentHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.StockOrderAmendmentResult;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문 정정 이력을 준비한 뒤 증권사 정정을 실행하고 결과를 기록합니다. */
@UseCase
@RequiredArgsConstructor
public class AmendStockOrderService implements AmendStockOrderUseCase {
	private final BrokerOrderAmendmentPort amendmentPort;
	private final OrderAmendmentHistoryPort historyPort;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;
	private final ClientOrderIdGenerator requestIdGenerator;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public StockOrderAmendmentResult amendOrder(final AmendStockOrderCommand command) {
		final EventTrace trace = eventTraceContext.current();
		final ClientOrderId requestId = requestIdGenerator.generate(command.broker());
		historyPort.prepare(prepare(command, trace, requestId));
		try {
			validateAmendableOrder(command);
			final BrokerOrderAmendmentResult brokerResult = amendmentPort.amendOrder(toBrokerCommand(command, requestId));
			final Instant acceptedAt = Instant.now(clock);
			historyPort.complete(complete(requestId, OrderRequestStatus.SUCCESS,
				brokerResult.amendedOrderId(), null, acceptedAt));
			return new StockOrderAmendmentResult(trace.orgEventIdValue(), requestId.value(),
				command.originalOrderId(), brokerResult.amendedOrderId(), OrderRequestStatus.SUCCESS, acceptedAt);
		} catch (final TradingException exception) {
			historyPort.complete(complete(requestId, OrderRequestStatus.FAILED,
				null, exception.getCode(), Instant.now(clock)));
			throw exception;
		}
	}

	private void validateAmendableOrder(final AmendStockOrderCommand command) {
		final BrokerOrderDetails originalOrder = amendmentPort.findOrder(
			command.accountSequence(), command.originalOrderId());
		if (!originalOrder.canAmend(command.quantity())) {
			throw new TradingException(TradingErrorCode.ORDER_AMENDMENT_NOT_ALLOWED);
		}
	}

	private RecordOrderAmendmentCommand.Prepare prepare(
		final AmendStockOrderCommand command,
		final EventTrace trace,
		final ClientOrderId requestId
	) {
		return RecordOrderAmendmentCommand.Prepare.builder()
			.requestId(requestId)
			.originalEventId(trace.orgEventId().uuid())
			.transactionDate(trace.orgEventId().transactionDate())
			.transactionTime(trace.orgEventId().transactionTime())
			.broker(command.broker().code())
			.accountSequence(command.accountSequence())
			.originalOrderId(command.originalOrderId())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.build();
	}

	private BrokerOrderAmendmentCommand toBrokerCommand(
		final AmendStockOrderCommand command,
		final ClientOrderId requestId
	) {
		return new BrokerOrderAmendmentCommand(command.accountSequence(), command.originalOrderId(),
			command.orderType(), command.quantity(), command.price(), requestId);
	}

	private RecordOrderAmendmentCommand.Complete complete(
		final ClientOrderId requestId,
		final OrderRequestStatus status,
		final String amendedOrderId,
		final String errorCode,
		final Instant completedAt
	) {
		return RecordOrderAmendmentCommand.Complete.builder()
			.requestId(requestId)
			.status(status)
			.amendedOrderId(amendedOrderId)
			.errorCode(errorCode)
			.completedAt(completedAt)
			.build();
	}
}
