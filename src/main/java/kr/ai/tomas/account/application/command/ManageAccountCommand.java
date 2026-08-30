package kr.ai.tomas.account.application.command;

import java.math.BigDecimal;
import java.time.Instant;

import kr.ai.tomas.account.domain.type.Market;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 저장하는 명령 모음입니다. */
public final class ManageAccountCommand {
	private ManageAccountCommand() {
	}

	@Builder
	public record RegisterBrokerage(
		ObjectId customerId,
		String broker,
		String accountNumber,
		String accountName,
		BigDecimal registeredAmount,
		Currency currency
	) {
	}

	@Builder
	public record RegisterTossBrokerage(
		ObjectId customerId,
		String accountNumber,
		int accountSequence,
		String accountName,
		BigDecimal registeredAmount,
		Currency currency
	) {
	}

	@Builder
	public record RegisterVirtual(
		ObjectId customerId,
		ObjectId brokerageAccountId,
		String subjectCode,
		String accountName
	) {
	}

	@Builder
	public record UpdateVirtual(
		ObjectId customerId,
		ObjectId accountId,
		String accountName
	) {
	}

	@Builder
	public record DeleteVirtual(
		ObjectId customerId,
		ObjectId accountId
	) {
	}

	@Builder
	public record Transfer(
		ObjectId customerId,
		ObjectId sourceAccountId,
		ObjectId targetAccountId,
		BigDecimal amount
	) {
	}

	@Builder
	public record SaveHolding(
		ObjectId accountId,
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal averagePrice,
		Currency currency
	) {
	}

	@Builder
	public record RecordTransaction(
		ObjectId transactionId,
		ObjectId accountId,
		String brokerTransactionId,
		String transactionType,
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal unitPrice,
		BigDecimal amount,
		Currency currency,
		Instant transactedAt
	) {
	}
}
