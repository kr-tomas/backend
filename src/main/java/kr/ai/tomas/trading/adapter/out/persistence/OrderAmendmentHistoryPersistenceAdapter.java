package kr.ai.tomas.trading.adapter.out.persistence;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderCancellationHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.out.OrderAmendmentHistoryPort;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문과 일대일로 연결된 최근 정정 이력을 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class OrderAmendmentHistoryPersistenceAdapter implements OrderAmendmentHistoryPort {
	private final OrderHistoryJpaRepository orderRepository;
	private final OrderAmendmentHistoryJpaRepository amendmentRepository;
	private final OrderCancellationHistoryJpaRepository cancellationRepository;

	@Override
	@Transactional
	public void prepare(final RecordOrderHistoryCommand.PrepareAmendment command) {
		final OrderHistoryEntity order = orderRepository.findByBrokerOrderIdForUpdate(command.originalBrokerOrderId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		if (hasCancellationBlockingAmendment(order)) {
			throw new TradingException(DUPLICATE_ORDER_AMENDMENT);
		}
		final OrderAmendmentHistoryEntity amendment = amendmentRepository
			.findByClientOrderIdForUpdate(order.getClientOrderId())
			.map(existing -> prepareExisting(existing, command))
			.orElseGet(() -> create(order, command));
		try {
			amendmentRepository.saveAndFlush(amendment);
		} catch (final DataIntegrityViolationException exception) {
			throw new TradingException(DUPLICATE_ORDER_AMENDMENT, exception);
		}
	}

	private boolean hasCancellationBlockingAmendment(final OrderHistoryEntity order) {
		return cancellationRepository.findById(order.getClientOrderId())
			.map(cancellation -> cancellation.blocksAmendment())
			.orElse(false);
	}

	@Override
	@Transactional
	public void complete(final RecordOrderHistoryCommand.CompleteAmendment command) {
		final OrderAmendmentHistoryEntity amendment = amendmentRepository
			.findByOriginalBrokerOrderId(command.originalBrokerOrderId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		if (command.status() == OrderRequestStatus.SUCCESS) {
			amendment.markSuccess(command.amendedBrokerOrderId(), command.completedAt());
		} else if (command.status() == OrderRequestStatus.FAILED) {
			amendment.markFailure(command.errorCode(), command.completedAt());
		} else {
			throw new TradingException(ORDER_REQUEST_INVALID);
		}
		amendmentRepository.saveAndFlush(amendment);
	}

	private OrderAmendmentHistoryEntity prepareExisting(
		final OrderAmendmentHistoryEntity amendment,
		final RecordOrderHistoryCommand.PrepareAmendment command
	) {
		if (!amendment.canPrepare()) {
			throw new TradingException(DUPLICATE_ORDER_AMENDMENT);
		}
		amendment.prepare(command.originalEventId(), command.transactionDate(), command.transactionTime(),
			command.accountSequence(), command.originalBrokerOrderId(), command.orderType(),
			command.quantity(), command.price());
		return amendment;
	}

	private OrderAmendmentHistoryEntity create(
		final OrderHistoryEntity order,
		final RecordOrderHistoryCommand.PrepareAmendment command
	) {
		return OrderAmendmentHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(command.originalEventId())
			.transactionDate(command.transactionDate())
			.transactionTime(command.transactionTime())
			.accountSequence(command.accountSequence())
			.originalBrokerOrderId(command.originalBrokerOrderId())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.build();
	}
}
