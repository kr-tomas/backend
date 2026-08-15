package kr.ai.tomas.customer.application.command;

import java.util.UUID;

import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.Builder;

/** 고객, 증권사 등록과 정기 작업 구독 변경 명령입니다. */
public final class ManageCustomerCommand {
	private ManageCustomerCommand() {
	}

	@Builder
	public record RegisterCustomer(String emailAddress) {
	}

	@Builder
	public record RegisterBroker(
		UUID customerId,
		String brokerCode,
		String clientId,
		String clientSecret
	) {
	}

	@Builder
	public record ChangeScheduledJobSubscription(
		UUID customerId,
		ScheduledJobType jobType,
		boolean enabled
	) {
	}
}
