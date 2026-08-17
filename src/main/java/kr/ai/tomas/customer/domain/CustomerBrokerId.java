package kr.ai.tomas.customer.domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** 고객의 증권사 등록 복합 식별자입니다. */
@Embeddable
public record CustomerBrokerId(
	@Column(name = "customer_id", nullable = false, columnDefinition = "CHAR(36)")
	String customerId,
	@Column(name = "broker", nullable = false, length = 20)
	String broker
) implements Serializable {
}
