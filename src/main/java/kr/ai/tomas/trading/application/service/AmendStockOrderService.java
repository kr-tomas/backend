package kr.ai.tomas.trading.application.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.core.annotation.Order;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.in.AmendStockOrderUseCase;
import kr.ai.tomas.trading.application.port.out.BrokerOrderAmendmentPort;
import kr.ai.tomas.trading.application.port.out.OrderAmendmentHistoryPort;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;
import kr.ai.tomas.trading.application.result.StockOrderAmendmentResult;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/**
 * 주문 정정 이력을 준비한 뒤 증권사 정정을 실행하고 결과를 기록합니다.
 *
 * @deprecated 주문 정정 기능은 새로운 방식으로 제공될 예정이며,
 *             본 서비스는 더 이상 사용하지 않습니다.
 */
@Deprecated(since = "1")
@Order(value = Integer.MIN_VALUE)
@UseCase
@RequiredArgsConstructor
public class AmendStockOrderService implements AmendStockOrderUseCase {
	private final BrokerOrderAmendmentPort amendmentPort;
	private final OrderAmendmentHistoryPort historyPort;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	@Override
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public StockOrderAmendmentResult amendOrder(final AmendStockOrderCommand command) {
		final EventTrace trace = eventTraceContext.current();
		historyPort.prepare(prepare(command, trace));
		try {
			validateAmendableOrder(command);
			final BrokerOrderAmendmentResult brokerResult = amendmentPort.amendOrder(toBrokerCommand(command));
			final Instant acceptedAt = Instant.now(clock);
			historyPort.complete(complete(command.originalOrderId(), OrderRequestStatus.SUCCESS,
				brokerResult.amendedOrderId(), null, acceptedAt));
			return new StockOrderAmendmentResult(trace.orgEventIdValue(), command.originalOrderId(),
				brokerResult.amendedOrderId(), OrderRequestStatus.SUCCESS, acceptedAt);
		} catch (final TradingException exception) {
			historyPort.complete(complete(command.originalOrderId(), OrderRequestStatus.FAILED,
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

	private RecordOrderHistoryCommand.PrepareAmendment prepare(
		final AmendStockOrderCommand command,
		final EventTrace trace
	) {
		return RecordOrderHistoryCommand.PrepareAmendment.builder()
			.originalBrokerOrderId(command.originalOrderId())
			.originalEventId(trace.orgEventId().objectId())
			.transactionDate(trace.orgEventId().transactionDate())
			.transactionTime(trace.orgEventId().transactionTime())
			.accountSequence(command.accountSequence())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.build();
	}

	private BrokerOrderAmendmentCommand toBrokerCommand(final AmendStockOrderCommand command) {
		return new BrokerOrderAmendmentCommand(command.accountSequence(), command.originalOrderId(),
			command.orderType(), command.quantity(), command.price());
	}

	private RecordOrderHistoryCommand.CompleteAmendment complete(
		final String originalBrokerOrderId,
		final OrderRequestStatus status,
		final String amendedOrderId,
		final String errorCode,
		final Instant completedAt
	) {
		return RecordOrderHistoryCommand.CompleteAmendment.builder()
			.originalBrokerOrderId(originalBrokerOrderId)
			.status(status)
			.amendedBrokerOrderId(amendedOrderId)
			.errorCode(errorCode)
			.completedAt(completedAt)
			.build();
	}
}
