package kr.ai.tomas.trading.adapter.out.persistence;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderAmendmentCommand;
import kr.ai.tomas.trading.application.port.out.OrderAmendmentHistoryPort;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import lombok.RequiredArgsConstructor;

/** 주문 정정 요청과 결과 이력을 TRAD 스키마에 저장합니다. */
@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class OrderAmendmentHistoryPersistenceAdapter implements OrderAmendmentHistoryPort {
	private final OrderAmendmentHistoryJpaRepository repository;

	@Override
	public void prepare(final RecordOrderAmendmentCommand.Prepare command) {
		try {
			repository.saveAndFlush(toEntity(command));
		} catch (final DataIntegrityViolationException exception) {
			throw new TradingException(DUPLICATE_ORDER_AMENDMENT, exception);
		}
	}

	@Override
	public void complete(final RecordOrderAmendmentCommand.Complete command) {
		final OrderAmendmentHistoryEntity history = repository.findById(command.requestId())
			.orElseThrow(() -> new TradingException(ORDER_NOT_FOUND));
		if (command.status() == OrderRequestStatus.SUCCESS) {
			history.markSuccess(command.amendedOrderId(), command.completedAt());
		} else if (command.status() == OrderRequestStatus.FAILED) {
			history.markFailure(command.errorCode(), command.completedAt());
		} else {
			throw new TradingException(ORDER_REQUEST_INVALID);
		}
		repository.saveAndFlush(history);
	}

	private OrderAmendmentHistoryEntity toEntity(final RecordOrderAmendmentCommand.Prepare command) {
		return OrderAmendmentHistoryEntity.builder()
			.requestId(command.requestId())
			.originalEventId(command.originalEventId())
			.transactionDate(command.transactionDate())
			.transactionTime(command.transactionTime())
			.broker(command.broker())
			.accountSequence(command.accountSequence())
			.originalOrderId(command.originalOrderId())
			.orderType(command.orderType())
			.quantity(command.quantity())
			.price(command.price())
			.build();
	}
}
