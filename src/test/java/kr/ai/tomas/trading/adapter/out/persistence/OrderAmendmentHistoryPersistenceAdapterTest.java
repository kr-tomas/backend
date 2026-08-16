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

class OrderAmendmentHistoryPersistenceAdapterTest {
	private static final ClientOrderId CLIENT_ORDER_ID = new ClientOrderId("order-0001");
	private static final ObjectId ORG_EVENT_ID = ObjectId.of("aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa");
	private final OrderHistoryJpaRepository orderRepository = mock(OrderHistoryJpaRepository.class);
	private final OrderAmendmentHistoryJpaRepository amendmentRepository =
		mock(OrderAmendmentHistoryJpaRepository.class);
	private final OrderCancellationHistoryJpaRepository cancellationRepository =
		mock(OrderCancellationHistoryJpaRepository.class);
	private final OrderAmendmentHistoryPersistenceAdapter adapter =
		new OrderAmendmentHistoryPersistenceAdapter(orderRepository, amendmentRepository, cancellationRepository);

	@Test
	void 주문과_같은_clientOrderId로_정정_이력을_저장한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findByClientOrderIdForUpdate(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		adapter.prepare(prepare("original-order", BigDecimal.valueOf(71000)));

		final ArgumentCaptor<OrderAmendmentHistoryEntity> captor =
			ArgumentCaptor.forClass(OrderAmendmentHistoryEntity.class);
		verify(amendmentRepository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getClientOrderId()).isEqualTo(CLIENT_ORDER_ID);
		assertThat(captor.getValue().getOrderHistory()).isSameAs(order);
		assertThat(captor.getValue().getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 성공한_정정_이력은_새_토스_주문ID로_재사용한다() {
		final OrderHistoryEntity order = completedOrder("amended-order");
		final OrderAmendmentHistoryEntity amendment = amendment(order, "original-order");
		amendment.markSuccess("amended-order", Instant.parse("2026-08-14T00:01:00Z"));
		when(orderRepository.findByBrokerOrderIdForUpdate("amended-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findByClientOrderIdForUpdate(CLIENT_ORDER_ID)).thenReturn(Optional.of(amendment));

		adapter.prepare(prepare("amended-order", BigDecimal.valueOf(72000)));

		assertThat(amendment.getOriginalBrokerOrderId()).isEqualTo("amended-order");
		assertThat(amendment.getPrice()).isEqualByComparingTo("72000");
		assertThat(amendment.getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 진행중이거나_실패한_정정_이력은_중복으로_거절한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderAmendmentHistoryEntity amendment = amendment(order, "original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findByClientOrderIdForUpdate(CLIENT_ORDER_ID)).thenReturn(Optional.of(amendment));

		assertThatThrownBy(() -> adapter.prepare(prepare("original-order", BigDecimal.valueOf(71000))))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 진행중이거나_성공한_취소가_있으면_정정을_거절한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(cancellation(order)));

		assertThatThrownBy(() -> adapter.prepare(prepare("original-order", BigDecimal.valueOf(71000))))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 정정_저장_충돌은_중복_예외로_변환한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(order));
		when(amendmentRepository.findByClientOrderIdForUpdate(CLIENT_ORDER_ID)).thenReturn(Optional.empty());
		when(amendmentRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("conflict"));

		assertThatThrownBy(() -> adapter.prepare(prepare("original-order", BigDecimal.valueOf(71000))))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 정정할_주문이_없으면_예외를_던진다() {
		when(orderRepository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.prepare(prepare("original-order", BigDecimal.valueOf(71000))))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 정정_성공시_토스가_발급한_주문ID를_저장하고_원주문을_갱신한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderAmendmentHistoryEntity amendment = amendment(order, "original-order");
		when(amendmentRepository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.of(amendment));

		adapter.complete(complete(OrderRequestStatus.SUCCESS, "toss-amended-order", null));

		assertThat(amendment.getAmendedBrokerOrderId()).isEqualTo("toss-amended-order");
		assertThat(order.getBrokerOrderId()).isEqualTo("toss-amended-order");
		assertThat(amendment.getStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
	}

	@Test
	void 정정_실패시_원주문의_토스_주문ID를_유지한다() {
		final OrderHistoryEntity order = completedOrder("original-order");
		final OrderAmendmentHistoryEntity amendment = amendment(order, "original-order");
		when(amendmentRepository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.of(amendment));

		adapter.complete(complete(OrderRequestStatus.FAILED, null, "BROK00032"));

		assertThat(order.getBrokerOrderId()).isEqualTo("original-order");
		assertThat(amendment.getErrorCode()).isEqualTo("BROK00032");
	}

	@Test
	void 완료할_정정_이력이_없으면_예외를_던진다() {
		when(amendmentRepository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.SUCCESS, "amended-order", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 정정_완료_상태가_준비이면_예외를_던진다() {
		when(amendmentRepository.findByOriginalBrokerOrderId("original-order"))
			.thenReturn(Optional.of(amendment(completedOrder("original-order"), "original-order")));

		assertThatThrownBy(() -> adapter.complete(complete(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}

	private RecordOrderHistoryCommand.PrepareAmendment prepare(
		final String originalBrokerOrderId,
		final BigDecimal price
	) {
		return RecordOrderHistoryCommand.PrepareAmendment.builder()
			.originalBrokerOrderId(originalBrokerOrderId)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
			.accountSequence(1)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(price)
			.build();
	}

	private RecordOrderHistoryCommand.CompleteAmendment complete(
		final OrderRequestStatus status,
		final String amendedOrderId,
		final String errorCode
	) {
		return RecordOrderHistoryCommand.CompleteAmendment.builder()
			.originalBrokerOrderId("original-order")
			.status(status)
			.amendedBrokerOrderId(amendedOrderId)
			.errorCode(errorCode)
			.completedAt(Instant.parse("2026-08-14T00:02:00Z"))
			.build();
	}

	private OrderAmendmentHistoryEntity amendment(
		final OrderHistoryEntity order,
		final String originalBrokerOrderId
	) {
		return OrderAmendmentHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
			.accountSequence(1)
			.originalBrokerOrderId(originalBrokerOrderId)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(71000))
			.build();
	}

	private OrderCancellationHistoryEntity cancellation(final OrderHistoryEntity order) {
		return OrderCancellationHistoryEntity.builder()
			.orderHistory(order)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
			.accountSequence(1)
			.originalBrokerOrderId("original-order")
			.quantity(BigDecimal.ONE)
			.build();
	}

	private OrderHistoryEntity completedOrder(final String brokerOrderId) {
		final OrderHistoryEntity order = OrderHistoryEntity.builder()
			.clientOrderId(CLIENT_ORDER_ID)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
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
		order.markSuccess(brokerOrderId, Instant.parse("2026-08-14T00:00:00Z"));
		return order;
	}
}
