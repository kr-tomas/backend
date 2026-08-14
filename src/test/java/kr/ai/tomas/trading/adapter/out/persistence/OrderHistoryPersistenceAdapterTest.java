package kr.ai.tomas.trading.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.adapter.out.persistence.entity.OrderHistoryEntity;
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
	private static final ClientOrderId CLIENT_ORDER_ID = new ClientOrderId("order-0001");
	private static final UUID ORG_EVENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

	@Test
	void 준비_상태_이력을_저장한다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);

		/* when */
		adapter.prepare(prepareCommand());

		/* then */
		final ArgumentCaptor<OrderHistoryEntity> captor = ArgumentCaptor.forClass(OrderHistoryEntity.class);
		verify(repository).saveAndFlush(captor.capture());
		assertThat(captor.getValue().getClientOrderId()).isEqualTo(CLIENT_ORDER_ID.value());
		assertThat(captor.getValue().getStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 동일한_clientOrderId로_이미_접수된_경우_중복_예외로_변환한다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

		/* when, then */
		assertThatThrownBy(() -> adapter.prepare(prepareCommand()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_REQUEST.getCode());
	}

	@Test
	void 준비된_이력을_성공_상태로_갱신한다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity ready = readyEntity();
		when(repository.findById(CLIENT_ORDER_ID.value())).thenReturn(Optional.of(ready));

		/* when */
		adapter.complete(completeCommand(OrderRequestStatus.SUCCESS, "broker-order-1", null));

		/* then */
		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(ready.getBrokerOrderId()).isEqualTo("broker-order-1");
		verify(repository).saveAndFlush(ready);
	}

	@Test
	void 준비된_이력을_실패_상태와_에러코드로_갱신한다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity ready = readyEntity();
		when(repository.findById(CLIENT_ORDER_ID.value())).thenReturn(Optional.of(ready));

		/* when */
		adapter.complete(completeCommand(OrderRequestStatus.FAILED, null, "BROK00030"));

		/* then */
		assertThat(ready.getStatus()).isEqualTo(OrderRequestStatus.FAILED);
		assertThat(ready.getErrorCode()).isEqualTo("BROK00030");
	}

	@Test
	void 완료_상태가_준비_상태이면_예외를_던진다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity ready = readyEntity();
		when(repository.findById(CLIENT_ORDER_ID.value())).thenReturn(Optional.of(ready));

		/* when, then */
		assertThatThrownBy(() -> adapter.complete(completeCommand(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
	}

	@Test
	void 갱신할_준비_이력이_없으면_예외를_던진다() {
		/* given */
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		when(repository.findById(CLIENT_ORDER_ID.value())).thenReturn(Optional.empty());

		/* when, then */
		assertThatThrownBy(() -> adapter.complete(completeCommand(OrderRequestStatus.SUCCESS, "broker-order-1", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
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
			.clientOrderId(CLIENT_ORDER_ID.value())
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
}
