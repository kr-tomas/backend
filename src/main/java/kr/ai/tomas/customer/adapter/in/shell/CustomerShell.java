package kr.ai.tomas.customer.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.shell.core.command.CommandContext;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class CustomerShell {
	private final FindCustomerUseCase findCustomerUseCase;
	private final ManageCustomerUseCase manageCustomerUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "customer find", description = "고객 등록 정보를 조회합니다.")
	public String findCustomer(
		@Option(longName = "customer-id", required = true) final String customerId
	) {
		return shellOutput.print(findCustomerUseCase.findCustomer(ObjectId.of(customerId)));
	}

	@Command(name = "customer broker-register", description = "고객의 증권사 인증정보를 등록합니다.")
	public String registerBroker(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "broker", required = true) final String brokerCode,
		@Option(longName = "client-id", required = true) final String clientId,
		final CommandContext commandContext
	) throws Exception {
		final String clientSecret = new String(commandContext.inputReader().readPassword("Client secret: "));
		manageCustomerUseCase.registerBroker(ManageCustomerCommand.RegisterBroker.builder()
			.customerId(ObjectId.of(customerId))
			.brokerCode(brokerCode)
			.clientId(clientId)
			.clientSecret(clientSecret)
			.build());
		return "OK";
	}

	@Command(name = "customer scheduled-job", description = "고객의 정기 작업 구독을 변경합니다.")
	public String changeScheduledJobSubscription(
		@Option(longName = "customer-id", required = true) final String customerId,
		@Option(longName = "job-type", required = true) final ScheduledJobType jobType,
		@Option(longName = "enabled", required = true) final boolean enabled
	) {
		manageCustomerUseCase.changeScheduledJobSubscription(
			ManageCustomerCommand.ChangeScheduledJobSubscription.builder()
				.customerId(ObjectId.of(customerId))
				.jobType(jobType)
				.enabled(enabled)
				.build());
		return "OK";
	}
}
