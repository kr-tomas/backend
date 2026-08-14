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
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.AuditableEntity;
import kr.ai.tomas.common.persistence.UuidWithoutHyphenConverter;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.type.OrderRequestStatus;
import kr.ai.tomas.trading.domain.type.OrderType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** TRAD 스키마에 저장되는 주문 정정 요청·결과 이력입니다. */
@Getter
@Entity
@Table(name = "order_amendment_history", schema = "TRAD")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderAmendmentHistoryEntity extends AuditableEntity {
	@EmbeddedId
	private ClientOrderId requestId;
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(32)")
	private UUID originalEventId;
	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
	@Column(name = "broker", nullable = false, length = 20)
	private String broker;
	@Column(name = "account_sequence", nullable = false)
	private int accountSequence;
	@Column(name = "original_order_id", nullable = false, length = 100)
	private String originalOrderId;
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
	@Column(name = "amended_order_id", length = 100)
	private String amendedOrderId;
	@Column(name = "error_code", columnDefinition = "CHAR(9)")
	private String errorCode;
	@Column(name = "completed_at")
	private Instant completedAt;

	@Builder
	public OrderAmendmentHistoryEntity(
		final ClientOrderId requestId,
		final UUID originalEventId,
		final String transactionDate,
		final String transactionTime,
		final String broker,
		final int accountSequence,
		final String originalOrderId,
		final OrderType orderType,
		final BigDecimal quantity,
		final BigDecimal price
	) {
		this.requestId = requestId;
		this.originalEventId = originalEventId;
		this.transactionDate = transactionDate;
		this.transactionTime = transactionTime;
		this.broker = broker;
		this.accountSequence = accountSequence;
		this.originalOrderId = originalOrderId;
		this.orderType = orderType;
		this.quantity = quantity;
		this.price = price;
		this.status = OrderRequestStatus.READY;
	}

	public void markSuccess(final String amendedOrderId, final Instant completedAt) {
		this.status = OrderRequestStatus.SUCCESS;
		this.amendedOrderId = amendedOrderId;
		this.errorCode = null;
		this.completedAt = completedAt;
	}

	public void markFailure(final String errorCode, final Instant completedAt) {
		this.status = OrderRequestStatus.FAILED;
		this.errorCode = errorCode;
		this.completedAt = completedAt;
	}
}
