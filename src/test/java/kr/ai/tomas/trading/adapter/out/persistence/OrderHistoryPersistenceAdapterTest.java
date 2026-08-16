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
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderAmendmentHistoryEntity;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderCancellationHistoryEntity;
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
import kr.ai.tomas.trading.domain.type.StockMarket;

class OrderHistoryPersistenceAdapterTest {
	private final OrderAmendmentHistoryJpaRepository amendmentRepository =
		mock(OrderAmendmentHistoryJpaRepository.class);
	private final OrderCancellationHistoryJpaRepository cancellationRepository =
		mock(OrderCancellationHistoryJpaRepository.class);
	private static final ClientOrderId CLIENT_ORDER_ID = new ClientOrderId("order-0001");
	private static final ObjectId ORG_EVENT_ID = ObjectId.of("aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa");

	@Test
	void 준비_상태_이력을_저장한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);

		adapter.prepare(prepareCommand());

		final ArgumentCaptor<OrderHistoryEntity> captor = ArgumentCaptor.forClass(OrderHistoryEntity.class);
		verify(repository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getClientOrderId()).isEqualTo(CLIENT_ORDER_ID);
		assertThat(captor.getValue().getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 동일한_clientOrderId로_이미_접수된_경우_중복_예외로_변환한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

		assertThatThrownBy(() -> adapter.prepare(prepareCommand()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_REQUEST.getCode());
	}

	@Test
	void 준비된_이력을_성공_상태로_갱신한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		final OrderHistoryEntity ready = readyEntity();
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(ready));

		adapter.complete(completeCommand(OrderRequestStatus.SUCCESS, "broker-order-1", null));

		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(ready.getBrokerOrderId()).isEqualTo("broker-order-1");
		verify(repository).saveAndFlush(ready);
	}

	@Test
	void 준비된_이력을_실패_상태와_에러코드로_갱신한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		final OrderHistoryEntity ready = readyEntity();
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(ready));

		adapter.complete(completeCommand(OrderRequestStatus.FAILED, null, "BROK00030"));

		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.FAILED);
		assertThat(ready.getErrorCode()).isEqualTo("BROK00030");
	}

	@Test
	void 완료_상태가_준비_상태이면_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(readyEntity()));

		assertThatThrownBy(() -> adapter.complete(completeCommand(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}

	@Test
	void 갱신할_준비_이력이_없으면_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.complete(completeCommand(OrderRequestStatus.SUCCESS, "broker-order-1", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 정정된_주문번호로_내부_주문_관계를_조회한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = adapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("amended-order", Instant.EPOCH);
		final OrderAmendmentHistoryEntity amendment = OrderAmendmentHistoryEntity.builder()
			.orderHistory(history)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.accountSequence(1)
			.originalBrokerOrderId("original-order")
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.TEN)
			.build();
		amendment.markSuccess("amended-order", Instant.EPOCH);
		when(repository.findByBrokerOrderId("amended-order")).thenReturn(Optional.of(history));
		when(amendmentRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(amendment));
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		final var result = adapter.findByBrokerOrderId("amended-order").orElseThrow();

		assertThat(result.clientOrderId()).isEqualTo(CLIENT_ORDER_ID.value());
		assertThat(result.originalBrokerOrderId()).isEqualTo("original-order");
		assertThat(result.amendedBrokerOrderId()).isEqualTo("amended-order");
	}

	@Test
	void 내부_주문_관계가_없으면_빈_결과를_반환한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		when(repository.findByBrokerOrderId("unknown")).thenReturn(Optional.empty());
		when(amendmentRepository.findByOriginalBrokerOrderId("unknown")).thenReturn(Optional.empty());
		when(amendmentRepository.findByAmendedBrokerOrderId("unknown")).thenReturn(Optional.empty());
		when(cancellationRepository.findByOriginalBrokerOrderId("unknown")).thenReturn(Optional.empty());
		when(cancellationRepository.findByCancelledBrokerOrderId("unknown")).thenReturn(Optional.empty());

		assertThat(adapter(repository).findByBrokerOrderId("unknown")).isEmpty();
	}

	@Test
	void 취소된_주문번호로_내부_주문_관계를_조회한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("cancelled-order", Instant.EPOCH);
		final OrderCancellationHistoryEntity cancellation = OrderCancellationHistoryEntity.builder()
			.orderHistory(history)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260815")
			.transactionTime("09000000")
			.accountSequence(1)
			.originalBrokerOrderId("original-order")
			.quantity(BigDecimal.ONE)
			.build();
		cancellation.markSuccess("cancelled-order", Instant.EPOCH);
		when(repository.findByBrokerOrderId("cancelled-order")).thenReturn(Optional.of(history));
		when(amendmentRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());
		when(cancellationRepository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(cancellation));

		final var result = adapter(repository).findByBrokerOrderId("cancelled-order").orElseThrow();

		assertThat(result.originalBrokerOrderId()).isEqualTo("original-order");
		assertThat(result.cancelledBrokerOrderId()).isEqualTo("cancelled-order");
	}

	private RecordOrderHistoryCommand.Prepare prepareCommand() {
		return RecordOrderHistoryCommand.Prepare.builder()
			.clientOrderId(CLIENT_ORDER_ID)
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
			.broker("TOSS")
			.accountNumber("12345678")
			.market(StockMarket.KOSPI)
			.symbol(new Symbol("005930"))
			.side(OrderSide.BUY)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.TEN)
			.price(BigDecimal.valueOf(70000))
			.currency(Currency.KRW)
			.build();
	}

	private RecordOrderHistoryCommand.Complete completeCommand(
		final OrderRequestStatus status,
		final String brokerOrderId,
		final String errorCode
	) {
		return RecordOrderHistoryCommand.Complete.builder()
			.clientOrderId(CLIENT_ORDER_ID)
			.status(status)
			.brokerOrderId(brokerOrderId)
			.errorCode(errorCode)
			.completedAt(Instant.parse("2026-08-14T00:00:00Z"))
			.build();
	}

	private OrderHistoryEntity readyEntity() {
		return OrderHistoryEntity.builder()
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
	}

	private OrderHistoryPersistenceAdapter adapter(final OrderHistoryJpaRepository repository) {
		return new OrderHistoryPersistenceAdapter(repository, amendmentRepository, cancellationRepository);
	}
}
