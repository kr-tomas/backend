package kr.ai.tomas.customer.application.command;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.Builder;

/** 고객, 증권사 등록과 정기 작업 구독 변경 명령입니다. */
public final class ManageCustomerCommand {
	private ManageCustomerCommand() {
	}

	@Builder
	public record RegisterCustomer(String nickname, String emailAddress) {
	}

	@Builder
	public record RegisterBroker(
		ObjectId customerId,
		String brokerCode,
		String clientId,
		String clientSecret
	) {
	}

	@Builder
	public record ChangeScheduledJobSubscription(
		ObjectId customerId,
		ScheduledJobType jobType,
		boolean enabled
	) {
	}

	@Builder
	public record RegisterLlm(
		ObjectId customerId,
		String provider,
		String apiKey,
		String model
	) {
	}

	@Builder
	public record ChangeAutoTradingLlm(
		ObjectId customerId,
		String provider
	) {
	}
}
