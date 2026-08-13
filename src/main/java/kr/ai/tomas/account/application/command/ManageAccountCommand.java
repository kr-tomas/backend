package kr.ai.tomas.account.application.command;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import kr.ai.tomas.account.domain.type.Market;
import lombok.Builder;

/** 실제 증권사 계좌와 가상 계좌의 자산 이력을 저장하는 명령 모음입니다. */
public final class ManageAccountCommand {
	private ManageAccountCommand() {
	}

	@Builder
	public record RegisterBrokerage(
		UUID accountId,
		String broker,
		String accountNumber,
		String accountName,
		BigDecimal registeredAmount,
		String currency
	) {
	}

	@Builder
	public record RegisterTossBrokerage(
		UUID accountId,
		String accountNumber,
		int accountSequence,
		String accountName,
		BigDecimal registeredAmount,
		String currency
	) {
	}

	@Builder
	public record RegisterVirtual(
		UUID accountId,
		UUID brokerageAccountId,
		String accountName,
		BigDecimal registeredAmount,
		String currency
	) {
	}

	@Builder
	public record SaveHolding(
		UUID accountId,
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal averagePrice,
		String currency
	) {
	}

	@Builder
	public record RecordTransaction(
		UUID transactionId,
		UUID accountId,
		String brokerTransactionId,
		String transactionType,
		Market market,
		String symbol,
		BigDecimal quantity,
		BigDecimal unitPrice,
		BigDecimal amount,
		String currency,
		Instant transactedAt
	) {
	}
}
