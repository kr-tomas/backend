package kr.ai.tomas.trading.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.SearchableEncryptedStringConverter;
import kr.ai.tomas.common.persistence.UuidWithoutHyphenConverter;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 주문과 일대일로 연결되는 최근 주문 정정 이력입니다. */
@Getter
@Entity
@Table(name = "order_amendment_history", schema = "TRAD")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderAmendmentHistoryEntity extends AuditableEntity {
	@EmbeddedId
	private ClientOrderId clientOrderId;
	@MapsId
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "client_order_id", nullable = false)
	private OrderHistoryEntity orderHistory;
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(32)")
	private UUID originalEventId;
	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
	@Column(name = "account_sequence", nullable = false)
	private int accountSequence;
	@Column(name = "original_broker_order_id", nullable = false, length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String originalBrokerOrderId;
	@Column(name = "amended_broker_order_id", length = 512)
	@Convert(converter = SearchableEncryptedStringConverter.class)
	private String amendedBrokerOrderId;
	@Enumerated(EnumType.STRING)
	@Column(name = "order_type", nullable = false, length = 10)
	private OrderType orderType;
	@Column(name = "quantity", precision = 20, scale = 4)
	private BigDecimal quantity;
	@Column(name = "price", precision = 20, scale = 4)
	private BigDecimal price;
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 10)
	private OrderRequestStatus status;
	@Column(name = "error_code", columnDefinition = "CHAR(9)")
	private String errorCode;
	@Column(name = "completed_at")
	private Instant completedAt;

	@Builder
	public OrderAmendmentHistoryEntity(
		final OrderHistoryEntity orderHistory,
		final UUID originalEventId,
		final String transactionDate,
		final String transactionTime,
		final int accountSequence,
		final String originalBrokerOrderId,
		final OrderType orderType,
		final BigDecimal quantity,
		final BigDecimal price
	) {
		this.orderHistory = orderHistory;
		this.clientOrderId = orderHistory.getClientOrderId();
		prepare(originalEventId, transactionDate, transactionTime, accountSequence,
			originalBrokerOrderId, orderType, quantity, price);
	}

	public void prepare(
		final UUID originalEventId,
		final String transactionDate,
		final String transactionTime,
		final int accountSequence,
		final String originalBrokerOrderId,
		final OrderType orderType,
		final BigDecimal quantity,
		final BigDecimal price
	) {
		this.originalEventId = originalEventId;
		this.transactionDate = transactionDate;
		this.transactionTime = transactionTime;
		this.accountSequence = accountSequence;
		this.originalBrokerOrderId = originalBrokerOrderId;
		this.amendedBrokerOrderId = null;
		this.orderType = orderType;
		this.quantity = quantity;
		this.price = price;
		this.status = OrderRequestStatus.READY;
		this.errorCode = null;
		this.completedAt = null;
	}

	public boolean canPrepare() {
		return status == OrderRequestStatus.SUCCESS;
	}

	public void markSuccess(final String amendedBrokerOrderId, final Instant completedAt) {
		this.amendedBrokerOrderId = amendedBrokerOrderId;
		this.status = OrderRequestStatus.SUCCESS;
		this.errorCode = null;
		this.completedAt = completedAt;
		orderHistory.replaceBrokerOrderId(amendedBrokerOrderId);
	}

	public void markFailure(final String errorCode, final Instant completedAt) {
		this.status = OrderRequestStatus.FAILED;
		this.errorCode = errorCode;
		this.completedAt = completedAt;
	}
}
