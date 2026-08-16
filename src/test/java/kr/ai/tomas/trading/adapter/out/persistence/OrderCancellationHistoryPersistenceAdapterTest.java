package kr.ai.tomas.trading.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderCancellationHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderAmendmentHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderCancellationHistoryJpaRepository;
import kr.ai.tomas.trading.adapter.out.persistence.repository.OrderHistoryJpaRepository;
import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;

class OrderCancellationHistoryPersistenceAdapterTest {
	private static final ClientOrderId CLIENT_ORDER_ID = new ClientOrderId("order-0001");
	private static final ObjectId ORG_EVENT_ID = ObjectId.of("aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa");
	private final OrderHistoryJpaRepository orderRepository = mock(OrderHistoryJpaRepository.class);
	private final OrderCancellationHistoryJpaRepository cancellationRepository =
		mock(OrderCancellationHistoryJpaRepository.class);
	private final OrderAmendmentHistoryJpaRepository amendmentRepository =
		mock(OrderAmendmentHistoryJpaRepository.class);
	private final OrderCancellationHistoryPersistenceAdapter adapter =
		new OrderCancellationHistoryPersistenceAdapter(orderRepository, cancellationRepository, amendmentRepository);

	@Test
	void 주문과_같은_clientOrderId로_취소_이력을_저장한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		adapter.prepare(prepare());

		final ArgumentCaptor<OrderCancellationHistoryEntity> captor =
			ArgumentCaptor.forClass(OrderCancellationHistoryEntity.class);
		verify(cancellationRepository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getClientOrderId()).isEqualTo(CLIENT_ORDER_ID);
		assertThat(captor.getValue().getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 진행중인_정정이_있으면_취소를_거절한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(amendment(order)));

		assertDuplicate(() -> adapter.prepare(prepare()));
	}

	@Test
	void 진행중이거나_성공한_취소는_중복으로_거절한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(cancellation(order)));

		assertDuplicate(() -> adapter.prepare(prepare()));
	}

	@Test
	void 성공한_취소의_원주문ID로_재요청하면_중복으로_거절한다() {
		final OrderCancellationHistoryEntity cancellation = cancellation(completedOrder("cancelled-order"));
		cancellation.markSuccess("cancelled-order", Instant.parse("2026-08-15T00:01:00Z"));
		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(cancellation));

		assertDuplicate(() -> adapter.prepare(prepare()));
		verifyNoInteractions(orderRepository);
	}

	@Test
	void 실패한_취소는_다시_준비할_수_있다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderCancellationHistoryEntity cancellation = cancellation(order);
		cancellation.markFailure("BROK00034", Instant.parse("2026-08-15T00:01:00Z"));
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(cancellation));

		adapter.prepare(prepare());

		assertThat(cancellation.getStatus()).isEqualTo(OrderRequestStatus.READY);
		assertThat(cancellation.getErrorCode()).isNull();
	}

	@Test
	void 취소_저장_충돌은_중복_예외로_변환한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.saveAndFlush(any()))
			.thenThrow(new DataIntegrityViolationException("conflict"));

		assertDuplicate(() -> adapter.prepare(prepare()));
	}

	@Test
	void 원주문이_없으면_취소_준비_예외를_던진다() {
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.prepare(prepare()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 실패한_취소는_원주문ID로_재요청할_수_있다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderCancellationHistoryEntity cancellation = cancellation(order);
		cancellation.markFailure("BROK00034", Instant.EPOCH);
		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(cancellation));
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(cancellation));

		adapter.prepare(prepare());

		assertThat(cancellation.getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 완료된_정정은_취소를_막지_않는다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderAmendmentHistoryEntity amendment = amendment(order);
		amendment.markSuccess("amended-order", Instant.EPOCH);
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(amendment));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		adapter.prepare(prepare());

		verify(cancellationRepository).saveAndFlush(any());
	}

	@Test
	void 취소_상태는_실패가_아니면_정정을_막는다() {
		final OrderCancellationHistoryEntity cancellation = cancellation(completedOrder("original-order"));

		assertThat(cancellation.blocksAmendment()).isTrue();
		cancellation.markFailure("BROK00034", Instant.EPOCH);
		assertThat(cancellation.blocksAmendment()).isFalse();
	}

	@Test
	void 취소_성공시_토스가_발급한_주문ID를_저장하고_원주문을_갱신한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderCancellationHistoryEntity cancellation = cancellation(order);
		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(cancellation));

		adapter.complete(complete(OrderRequestStatus.SUCCESS, "cancelled-order", null));

		assertThat(cancellation.getCancelledBrokerOrderId()).isEqualTo("cancelled-order");
		assertThat(order.getBrokerOrderId()).isEqualTo("cancelled-order");
		assertThat(order.getStatus()).isEqualTo(OrderRequestStatus.CANCEL);
	}

	@Test
	void 취소_실패시_원주문의_토스_주문ID를_유지한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderCancellationHistoryEntity cancellation = cancellation(order);
		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(cancellation));

		adapter.complete(complete(OrderRequestStatus.FAILED, null, "BROK00034"));

		assertThat(order.getBrokerOrderId()).isEqualTo("original-order");
		assertThat(order.getStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(cancellation.getErrorCode()).isEqualTo("BROK00034");
	}

	@Test
	void 완료할_취소_이력이_없거나_상태가_준비이면_예외를_던진다() {
		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.empty());
		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.SUCCESS, "cancelled-order", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());

		when(cancellationRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(cancellation(completedOrder("original-order"))));
		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}

	private void assertDuplicate(final ThrowingCallable callable) {
		assertThatThrownBy(callable)
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_CANCELLATION.getCode());
	}

	private RecordOrderHistoryCommand.PrepareCancellation prepare() {
		return RecordOrderHistoryCommand.PrepareCancellation.builder()
			.originalBrokerOrderId("original-order")
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.accountSequence(1)
			.quantity(BigDecimal.ONE)
			.build();
	}

	private RecordOrderHistoryCommand.CompleteCancellation complete(
		final OrderRequestStatus status,
		final String cancelledOrderId,
		final String errorCode
	) {
		return RecordOrderHistoryCommand.CompleteCancellation.builder()
			.originalBrokerOrderId("original-order")
			.status(status)
			.cancelledBrokerOrderId(cancelledOrderId)
			.errorCode(errorCode)
			.completedAt(Instant.parse("2026-08-15T00:02:00Z"))
			.build();
	}

	private OrderCancellationHistoryEntity cancellation(final OrderHistoryEntity order) {
		return OrderCancellationHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.accountSequence(1)
			.originalBrokerOrderId("original-order")
			.quantity(BigDecimal.ONE)
			.build();
	}

	private OrderAmendmentHistoryEntity amendment(final OrderHistoryEntity order) {
		return OrderAmendmentHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.accountSequence(1)
			.originalBrokerOrderId("original-order")
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.TEN)
			.build();
	}

	private OrderHistoryEntity completedOrder(final String brokerOrderId) {
		final OrderHistoryEntity order = OrderHistoryEntity.builder()
			.clientOrderId(CLIENT_ORDER_ID)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.broker("TOSS")
			.accountNumber("12345678")
			.market("KOSPI")
			.symbol(new Symbol("005930"))
			.side(OrderSide.BUY)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.TEN)
			.price(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build();
		order.markSuccess(brokerOrderId, Instant.parse("2026-08-15T00:00:00Z"));
		return order;
	}
}
