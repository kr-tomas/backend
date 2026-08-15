package kr.ai.tomas.trading.adapter.out.persistence;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderCancellationHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderCancellationHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.out.OrderHistoryPort;
import kr.ai.tomas.trading.application.port.out.OrderHistoryQueryPort;
import kr.ai.tomas.trading.application.result.OrderHistoryQueryResult;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 주문 요청과 결과 이력을 TRAD 스키마에 저장하는 Out Adapter입니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class OrderHistoryPersistenceAdapter implements OrderHistoryPort, OrderHistoryQueryPort {
	private final OrderHistoryJpaRepository historyRepository;
	private final OrderAmendmentHistoryJpaRepository amendmentRepository;
	private final OrderCancellationHistoryJpaRepository cancellationRepository;

	@Override
	public Optional<OrderHistoryQueryResult> findByBrokerOrderId(final String brokerOrderId) {
		return findHistory(brokerOrderId).map(this::toQueryResult);
	}

	@Override
	public void prepare(final RecordOrderHistoryCommand.Prepare command) {
		try {
			historyRepository.saveAndFlush(toHistoryEntity(command));
		} catch (final DataIntegrityViolationException exception) {
			throw new TradingException(DUPLICATE_ORDER_REQUEST, exception);
		}
	}

	@Override
	public void complete(final RecordOrderHistoryCommand.Complete command) {
		final OrderHistoryEntity history = historyRepository.findById(command.clientOrderId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		switch (command.status()) {
			case SUCCESS -> history.markSuccess(command.brokerOrderId(), command.completedAt());
			case FAILED -> history.markFailure(command.errorCode(), command.completedAt());
			default -> throw new TradingException(ORDER_REQUEST_INVALID);
		}
		historyRepository.saveAndFlush(history);
	}

	/** 준비 상태 이력 Entity를 생성합니다. */
	private OrderHistoryEntity toHistoryEntity(final RecordOrderHistoryCommand.Prepare command) {
		return OrderHistoryEntity.builder()
			.clientOrderId(command.clientOrderId())
			.originalEventId(command.originalEventId())
			.transactionDate(command.transactionDate())
			.transactionTime(command.transactionTime())
			.broker(command.broker())
			.accountNumber(command.accountNumber())
			.market(command.market().name())
			.symbol(command.symbol())
			.side(command.side())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.currency(command.currency())
			.build();
	}

	private Optional<OrderHistoryEntity> findHistory(final String brokerOrderId) {
		return historyRepository.findByBrokerOrderId(brokerOrderId)
			.or(() -> amendmentRepository.findByOriginalBrokerOrderId(brokerOrderId)
				.map(OrderAmendmentHistoryEntity::getOrderHistory))
			.or(() -> amendmentRepository.findByAmendedBrokerOrderId(brokerOrderId)
				.map(OrderAmendmentHistoryEntity::getOrderHistory))
			.or(() -> cancellationRepository.findByOriginalBrokerOrderId(brokerOrderId)
				.map(OrderCancellationHistoryEntity::getOrderHistory))
			.or(() -> cancellationRepository.findByCancelledBrokerOrderId(brokerOrderId)
				.map(OrderCancellationHistoryEntity::getOrderHistory));
	}

	private OrderHistoryQueryResult toQueryResult(final OrderHistoryEntity history) {
		final var amendment = amendmentRepository.findById(history.getClientOrderId()).orElse(null);
		final var cancellation = cancellationRepository.findById(history.getClientOrderId()).orElse(null);
		final String originalBrokerOrderId = Optional.ofNullable(amendment)
			.map(OrderAmendmentHistoryEntity::getOriginalBrokerOrderId)
			.or(() -> Optional.ofNullable(cancellation)
				.map(OrderCancellationHistoryEntity::getOriginalBrokerOrderId))
			.orElse(history.getBrokerOrderId());
		return new OrderHistoryQueryResult(history.getAccountNumber(), history.getClientOrderId().value(),
			history.getBrokerOrderId(), originalBrokerOrderId,
			amendment == null ? null : amendment.getAmendedBrokerOrderId(),
			cancellation == null ? null : cancellation.getCancelledBrokerOrderId());
	}
}
