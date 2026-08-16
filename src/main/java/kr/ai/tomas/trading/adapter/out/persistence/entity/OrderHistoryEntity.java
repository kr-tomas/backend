package kr.ai.tomas.trading.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdConverter;
import kr.ai.tomas.trading.adapter.out.persistence.converter.SymbolConverter;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** TRAD 스키마에 저장되는 주문 요청·결과 이력입니다. */
@Getter
@Entity
@Table(name = "order_history", schema = "TRAD")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderHistoryEntity extends AuditableEntity {
	@EmbeddedId
	private ClientOrderId clientOrderId;
	@Convert(converter = ObjectIdConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(36)")
	private ObjectId originalEventId;
	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
	@Column(name = "broker", nullable = false, length = 20)
	private String broker;
	@Column(name = "account_number", nullable = false, length = 512)
	@Convert(converter = EncryptedStringConverter.class)
	private String accountNumber;
	@Column(name = "market", nullable = false, length = 10)
	private String market;
	@Convert(converter = SymbolConverter.class)
	@Column(name = "symbol", nullable = false, length = 6)
	private Symbol symbol;
	@Enumerated(EnumType.STRING)
	@Column(name = "side", nullable = false, length = 10)
	private OrderSide side;
	@Enumerated(EnumType.STRING)
	@Column(name = "order_type", nullable = false, length = 10)
	private OrderType orderType;
	@Column(name = "quantity", nullable = false, precision = 20, scale = 4)
	private BigDecimal quantity;
	@Column(name = "price", precision = 20, scale = 4)
	private BigDecimal price;
	@Enumerated(EnumType.STRING)
	@Column(name = "currency", nullable = false, length = 3)
	private Currency currency;
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 10)
	private OrderRequestStatus status;
	@Column(name = "broker_order_id", length = 100)
	private String brokerOrderId;
	@Column(name = "error_code", columnDefinition = "CHAR(9)")
	private String errorCode;
	@Column(name = "completed_at")
	private Instant completedAt;

	@Builder
	public OrderHistoryEntity(
		final ClientOrderId clientOrderId,
		final ObjectId originalEventId,
		final String transactionDate,
		final String transactionTime,
		final String broker,
		final String accountNumber,
		final String market,
		final Symbol symbol,
		final OrderSide side,
		final OrderType orderType,
		final BigDecimal quantity,
		final BigDecimal price,
		final Currency currency
	) {
		this.clientOrderId = clientOrderId;
		this.originalEventId = originalEventId;
		this.transactionDate = transactionDate;
		this.transactionTime = transactionTime;
		this.broker = broker;
		this.accountNumber = accountNumber;
		this.market = market;
		this.symbol = symbol;
		this.side = side;
		this.orderType = orderType;
		this.quantity = quantity;
		this.price = price;
		this.currency = currency;
		this.status = OrderRequestStatus.READY;
	}

	/** 준비 중 이력을 주문 성공 상태로 변경합니다. */
	public void markSuccess(final String brokerOrderId, final Instant completedAt) {
		this.status = OrderRequestStatus.SUCCESS;
		this.brokerOrderId = brokerOrderId;
		this.errorCode = null;
		this.completedAt = completedAt;
	}

	/** 준비 중 이력을 주문 실패 상태로 변경합니다. */
	public void markFailure(final String errorCode, final Instant completedAt) {
		this.status = OrderRequestStatus.FAILED;
		this.errorCode = errorCode;
		this.completedAt = completedAt;
	}

	public void replaceBrokerOrderId(final String amendedBrokerOrderId) {
		this.brokerOrderId = amendedBrokerOrderId;
	}

	/** 취소가 성공한 주문을 취소 상태로 변경합니다. */
	public void markCancelled(final Instant completedAt) {
		this.status = OrderRequestStatus.CANCEL;
		this.errorCode = null;
		this.completedAt = completedAt;
	}
}
