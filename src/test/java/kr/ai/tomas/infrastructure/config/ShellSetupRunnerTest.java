package kr.ai.tomas.infrastructure.config;

import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.jline.terminal.Terminal;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;

class ShellSetupRunnerTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private final FindCustomerConfigurationUseCase findConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);
	private final Terminal terminal = mock(Terminal.class, RETURNS_DEEP_STUBS);
	private final ShellSetupRunner runner = new ShellSetupRunner(findConfigurationUseCase, terminal);

	@Test
	void 필수_설정이_있으면_등록_상태만_출력한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT")).thenReturn(Optional.of(llm()));

		runner.run(new DefaultApplicationArguments());

		verify(terminal.writer()).println("1. EMAIL: 등록됨");
		verify(terminal.writer()).println("2. 증권사 토큰: 등록됨");
		verify(terminal.writer()).println("3. LLM: 등록됨");
		verify(terminal.writer(), never()).println("\n등록 명령");
	}

	@Test
	void 필수_설정이_없으면_등록_명령을_안내한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting()).thenReturn(Optional.empty());

		runner.run(new DefaultApplicationArguments());

		verify(terminal.writer()).println("1. EMAIL: 미등록");
		verify(terminal.writer()).println("2. 증권사 토큰: 미등록");
		verify(terminal.writer()).println("3. LLM: 미등록");
		verify(terminal.writer()).println("- EMAIL: customer register --email <email>");
		verify(terminal.writer()).println(
			"- 증권사 토큰: customer broker-register --customer-id <customer-id> --broker TOSS --client-id <client-id>");
		verify(terminal.writer()).println(
			"- LLM: customer llm-register --customer-id <customer-id> --provider <CHATGPT|CLAUDE|GEMINI> --model <model>");
	}

	@Test
	void 이메일만_등록되어_있으면_customerId가_포함된_명령을_안내한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting()).thenReturn(Optional.empty());

		runner.run(new DefaultApplicationArguments());

		verify(terminal.writer()).println("1. EMAIL: 등록됨");
		verify(terminal.writer()).println("- 증권사 토큰: customer broker-register --customer-id "
			+ CUSTOMER_ID.value() + " --broker TOSS --client-id <client-id>");
		verify(terminal.writer()).println("- 자동매매 LLM: customer auto-trading-llm --customer-id "
			+ CUSTOMER_ID.value() + " --provider <CHATGPT|CLAUDE|GEMINI>");
	}

	private BrokerCredentialResult broker() {
		return new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "client-id", "client-secret");
	}

	private CustomerResult customer() {
		return new CustomerResult(CUSTOMER_ID, "customer@example.com", List.of(), List.of());
	}

	private LlmSettingResult llm() {
		return new LlmSettingResult(CUSTOMER_ID, "CHATGPT", "api-key", "gpt-5");
	}
}
