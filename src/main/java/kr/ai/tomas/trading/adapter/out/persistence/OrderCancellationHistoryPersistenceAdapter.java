package kr.ai.tomas.trading.adapter.out.persistence;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderCancellationHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderCancellationHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.out.OrderCancellationHistoryPort;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문과 일대일로 연결된 최근 취소 이력을 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class OrderCancellationHistoryPersistenceAdapter implements OrderCancellationHistoryPort {
	private final OrderHistoryJpaRepository orderRepository;
	private final OrderCancellationHistoryJpaRepository cancellationRepository;
	private final OrderAmendmentHistoryJpaRepository amendmentRepository;

	@Override
	@Transactional
	public void prepare(final RecordOrderHistoryCommand.PrepareCancellation command) {
		if (hasCompletedOrPendingCancellation(command.originalBrokerOrderId())) {
			throw new TradingException(DUPLICATE_ORDER_CANCELLATION);
		}
		final OrderHistoryEntity order = orderRepository.findByBrokerOrderIdForUpdate(command.originalBrokerOrderId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		if (hasAmendmentInProgress(order)) {
			throw new TradingException(DUPLICATE_ORDER_CANCELLATION);
		}
		final OrderCancellationHistoryEntity cancellation = cancellationRepository.findById(order.getClientOrderId())
			.map(existing -> prepareExisting(existing, command))
			.orElseGet(() -> create(order, command));
		try {
			cancellationRepository.saveAndFlush(cancellation);
		} catch (final DataIntegrityViolationException exception) {
			throw new TradingException(DUPLICATE_ORDER_CANCELLATION, exception);
		}
	}

	private boolean hasCompletedOrPendingCancellation(final String originalBrokerOrderId) {
		return cancellationRepository.findByOriginalBrokerOrderId(originalBrokerOrderId)
			.map(cancellation -> !cancellation.canPrepare())
			.orElse(false);
	}

	@Override
	@Transactional
	public void complete(final RecordOrderHistoryCommand.CompleteCancellation command) {
		final OrderCancellationHistoryEntity cancellation = cancellationRepository
			.findByOriginalBrokerOrderId(command.originalBrokerOrderId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		if (command.status() == OrderRequestStatus.SUCCESS) {
			cancellation.markSuccess(command.cancelledBrokerOrderId(), command.completedAt());
		} else if (command.status() == OrderRequestStatus.FAILED) {
			cancellation.markFailure(command.errorCode(), command.completedAt());
		} else {
			throw new TradingException(ORDER_REQUEST_INVALID);
		}
		cancellationRepository.saveAndFlush(cancellation);
	}

	private boolean hasAmendmentInProgress(final OrderHistoryEntity order) {
		return amendmentRepository.findById(order.getClientOrderId())
			.map(amendment -> amendment.getStatus() == OrderRequestStatus.READY)
			.orElse(false);
	}

	private OrderCancellationHistoryEntity prepareExisting(
		final OrderCancellationHistoryEntity cancellation,
		final RecordOrderHistoryCommand.PrepareCancellation command
	) {
		if (!cancellation.canPrepare()) {
			throw new TradingException(DUPLICATE_ORDER_CANCELLATION);
		}
		cancellation.prepare(command.originalEventId(), command.transactionDate(), command.transactionTime(),
			command.accountSequence(), command.originalBrokerOrderId(), command.quantity());
		return cancellation;
	}

	private OrderCancellationHistoryEntity create(
		final OrderHistoryEntity order,
		final RecordOrderHistoryCommand.PrepareCancellation command
	) {
		return OrderCancellationHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(command.originalEventId())
			.transactionDate(command.transactionDate())
			.transactionTime(command.transactionTime())
			.accountSequence(command.accountSequence())
			.originalBrokerOrderId(command.originalBrokerOrderId())
			.quantity(command.quantity())
			.build();
	}
}
