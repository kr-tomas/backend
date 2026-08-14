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
		assertThat(captor.getValue().getClientOrderId()).isEqualTo(CLIENT_ORDER_ID);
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
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(ready));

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
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(ready));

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
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.of(ready));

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
		when(repository.findById(CLIENT_ORDER_ID)).thenReturn(Optional.empty());

		/* when, then */
		assertThatThrownBy(() -> adapter.complete(completeCommand(OrderRequestStatus.SUCCESS, "broker-order-1", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 기존_주문_행에_정정_준비_상태를_기록한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		when(repository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(history));

		adapter.prepareAmendment(prepareAmendment());

		assertThat(history.getOriginalBrokerOrderId()).isEqualTo("original-order");
		assertThat(history.getAmendmentStatus()).isEqualTo(OrderRequestStatus.READY);
		assertThat(history.getQuantity()).isEqualByComparingTo("10");
		assertThat(history.getAmendmentPrice()).isEqualByComparingTo("71000");
		verify(repository).saveAndFlush(history);
	}

	@Test
	void 이미_정정된_원주문이면_중복_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		history.prepareAmendment(ORG_EVENT_ID, "20260814", "01164619", 1,
			"original-order", OrderType.LIMIT, BigDecimal.ONE, BigDecimal.valueOf(71000));
		when(repository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(history));

		assertThatThrownBy(() -> adapter.prepareAmendment(prepareAmendment()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 정정_준비_저장중_충돌하면_중복_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		when(repository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.of(history));
		when(repository.saveAndFlush(history)).thenThrow(new DataIntegrityViolationException("conflict"));

		assertThatThrownBy(() -> adapter.prepareAmendment(prepareAmendment()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_AMENDMENT.getCode());
	}

	@Test
	void 정정할_주문이_없으면_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		when(repository.findByBrokerOrderIdForUpdate("original-order")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.prepareAmendment(prepareAmendment()))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 성공한_정정의_새_토스_주문ID로_다시_정정할_수_있다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		history.prepareAmendment(ORG_EVENT_ID, "20260814", "01164619", 1,
			"original-order", OrderType.LIMIT, BigDecimal.ONE, BigDecimal.valueOf(71000));
		history.markAmendmentSuccess("amended-order", Instant.parse("2026-08-14T00:01:00Z"));
		when(repository.findByBrokerOrderIdForUpdate("amended-order")).thenReturn(Optional.of(history));

		adapter.prepareAmendment(RecordOrderHistoryCommand.PrepareAmendment.builder()
			.originalBrokerOrderId("amended-order")
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01174619")
			.accountSequence(1)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(72000))
			.build());

		assertThat(history.getOriginalBrokerOrderId()).isEqualTo("amended-order");
		assertThat(history.getAmendmentStatus()).isEqualTo(OrderRequestStatus.READY);
	}

	@Test
	void 정정_성공시_토스증권이_발급한_주문ID로_교체한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		history.prepareAmendment(ORG_EVENT_ID, "20260814", "01164619", 1,
			"original-order", OrderType.LIMIT, BigDecimal.ONE, BigDecimal.valueOf(71000));
		when(repository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.of(history));

		adapter.completeAmendment(completeAmendment(OrderRequestStatus.SUCCESS, "toss-amended-order", null));

		assertThat(history.getBrokerOrderId()).isEqualTo("toss-amended-order");
		assertThat(history.getAmendmentStatus()).isEqualTo(OrderRequestStatus.SUCCESS);
		assertThat(history.getPrice()).isEqualByComparingTo("71000");
	}

	@Test
	void 정정_실패시_기존_토스증권_주문ID를_유지한다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		final OrderHistoryEntity history = readyEntity();
		history.markSuccess("original-order", Instant.parse("2026-08-14T00:00:00Z"));
		history.prepareAmendment(ORG_EVENT_ID, "20260814", "01164619", 1,
			"original-order", OrderType.LIMIT, BigDecimal.ONE, BigDecimal.valueOf(71000));
		when(repository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.of(history));

		adapter.completeAmendment(completeAmendment(OrderRequestStatus.FAILED, null, "BROK00032"));

		assertThat(history.getBrokerOrderId()).isEqualTo("original-order");
		assertThat(history.getAmendmentErrorCode()).isEqualTo("BROK00032");
		assertThat(history.getPrice()).isEqualByComparingTo("70000");
	}

	@Test
	void 완료할_정정_이력이_없으면_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		when(repository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> adapter.completeAmendment(
			completeAmendment(OrderRequestStatus.SUCCESS, "amended-order", null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
	}

	@Test
	void 정정_완료_상태가_준비이면_예외를_던진다() {
		final OrderHistoryJpaRepository repository = mock(OrderHistoryJpaRepository.class);
		final OrderHistoryPersistenceAdapter adapter = new OrderHistoryPersistenceAdapter(repository);
		when(repository.findByOriginalBrokerOrderId("original-order")).thenReturn(Optional.of(readyEntity()));

		assertThatThrownBy(() -> adapter.completeAmendment(
			completeAmendment(OrderRequestStatus.READY, null, null)))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_REQUEST_INVALID.getCode());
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

	private RecordOrderHistoryCommand.PrepareAmendment prepareAmendment() {
		return RecordOrderHistoryCommand.PrepareAmendment.builder()
			.originalBrokerOrderId("original-order")
			.originalEventId(ORG_EVENT_ID)
			.transactionDate("20260814")
			.transactionTime("01164619")
			.accountSequence(1)
			.orderType(OrderType.LIMIT)
			.quantity(BigDecimal.ONE)
			.price(BigDecimal.valueOf(71000))
			.build();
	}

	private RecordOrderHistoryCommand.CompleteAmendment completeAmendment(
		final OrderRequestStatus status,
		final String amendedOrderId,
		final String errorCode
	) {
		return RecordOrderHistoryCommand.CompleteAmendment.builder()
			.originalBrokerOrderId("original-order")
			.status(status)
			.amendedBrokerOrderId(amendedOrderId)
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
}
