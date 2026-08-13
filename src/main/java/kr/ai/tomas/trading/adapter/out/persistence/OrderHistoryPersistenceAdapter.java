package kr.ai.tomas.trading.adapter.out.persistence;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.application.port.out.OrderHistoryPort;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 주문 요청과 결과 이력을 TRAD 스키마에 저장하는 Out Adapter입니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class OrderHistoryPersistenceAdapter implements OrderHistoryPort {
	private final OrderHistoryJpaRepository historyRepository;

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
		final OrderHistoryEntity history = historyRepository.findById(command.clientOrderId().value())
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
			.clientOrderId(command.clientOrderId().value())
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
}
