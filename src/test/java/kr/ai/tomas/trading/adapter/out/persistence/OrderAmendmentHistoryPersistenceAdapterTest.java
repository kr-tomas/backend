package kr.ai.tomas.trading.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderAmendmentCommand;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderType;

class OrderAmendmentHistoryPersistenceAdapterTest {
	private static final ClientOrderId REQUEST_ID = new ClientOrderId("request-1");
	private final OrderAmendmentHistoryJpaRepository repository = mock(OrderAmendmentHistoryJpaRepository.class);
	private final OrderAmendmentHistoryPersistenceAdapter adapter =
		new OrderAmendmentHistoryPersistenceAdapter(repository);

	@Test
	void 준비_상태_정정_이력을_저장한다() {
		adapter.prepare(prepare());

		final ArgumentCaptor<OrderAmendmentHistoryEntity> captor =
			ArgumentCaptor.forClass(OrderAmendmentHistoryEntity.class);
		verify(repository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getStatus()).isEqualTo(OrderRequestStatus.READY);
		assertThat(captor.getValue().getOriginalOrderId()).isEqualTo("original-order");
	}

	@Test
	void 중복_정정_요청이면_예외를_던진다() {
		when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

		assertThatThrownBy(() -> adapter.prepare(prepare()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 준비된_정정_이력을_성공_상태로_갱신한다() {
		final OrderAmendmentHistoryEntity ready = ready();
		when(repository.findById(REQUEST_ID)).thenReturn(Optional.of(ready));

		adapter.complete(complete(OrderRequestStatus.SUCCESS, "amended-order", null));

		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(ready.getAmendedOrderId()).isEqualTo("amended-order");
	}

	@Test
	void 준비된_정정_이력을_실패_상태로_갱신한다() {
		final OrderAmendmentHistoryEntity ready = ready();
		when(repository.findById(REQUEST_ID)).thenReturn(Optional.of(ready));

		adapter.complete(complete(OrderRequestStatus.FAILED, null, "BROK00032"));

		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.FAILED);
		assertThat(ready.getErrorCode()).isEqualTo("BROK00032");
	}

	@Test
	void 갱신할_정정_이력이_없으면_예외를_던진다() {
		when(repository.findById(REQUEST_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.SUCCESS, "amended-order", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 완료_상태가_준비_상태이면_예외를_던진다() {
		when(repository.findById(REQUEST_ID)).thenReturn(Optional.of(ready()));

		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}

	private RecordOrderAmendmentCommand.Prepare prepare() {
		return RecordOrderAmendmentCommand.Prepare.builder()
			.requestId(REQUEST_ID)
			.originalEventId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
			.transactionDate("20260814")
			.transactionTime("00000000")
			.broker("TOSS")
			.accountSequence(1)
			.originalOrderId("original-order")
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(70000))
			.build();
	}

	private RecordOrderAmendmentCommand.Complete complete(
		final OrderRequestStatus status,
		final String amendedOrderId,
		final String errorCode
	) {
		return RecordOrderAmendmentCommand.Complete.builder()
			.requestId(REQUEST_ID)
			.status(status)
			.amendedOrderId(amendedOrderId)
			.errorCode(errorCode)
			.completedAt(Instant.parse("2026-08-14T00:00:00Z"))
			.build();
	}

	private OrderAmendmentHistoryEntity ready() {
		return OrderAmendmentHistoryEntity.builder()
			.requestId(REQUEST_ID)
			.originalEventId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
			.transactionDate("20260814")
			.transactionTime("00000000")
			.broker("TOSS")
			.accountSequence(1)
			.originalOrderId("original-order")
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(70000))
			.build();
	}
}
