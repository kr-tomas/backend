package kr.ai.tomas.infrastructure.config;

import static org.mockito.Mockito.*;

import java.util.Optional;

import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;

class ShellSetupRunnerTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private final FindCustomerConfigurationUseCase findConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);
	private final ManageCustomerUseCase manageCustomerUseCase = mock(ManageCustomerUseCase.class);
	private final LineReader lineReader = mock(LineReader.class);
	private final Terminal terminal = mock(Terminal.class, RETURNS_DEEP_STUBS);
	private final ShellSetupRunner runner = new ShellSetupRunner(
		findConfigurationUseCase, manageCustomerUseCase, lineReader, terminal);

	@Test
	void 필수_설정이_있으면_등록_상태만_출력한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS"))
			.thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT"))
			.thenReturn(Optional.of(llm()));

		runner.run(new DefaultApplicationArguments());

		verifyNoInteractions(manageCustomerUseCase, lineReader);
		verify(terminal.writer()).println("1. EMAIL: 등록됨");
		verify(terminal.writer()).println("2. 증권사 토큰: 등록됨");
		verify(terminal.writer()).println("3. LLM: 등록됨");
	}

	@Test
	void 필수_설정이_없으면_입력받아_등록한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting()).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findLlmSetting("CHATGPT")).thenReturn(Optional.empty());
		when(manageCustomerUseCase.registerCustomer(any())).thenReturn(CUSTOMER_ID);
		when(lineReader.readLine("고객 이메일: ")).thenReturn("customer@example.com");
		when(lineReader.readLine("Toss client ID: ")).thenReturn("client-id");
		when(lineReader.readLine("Toss client secret: ", '*')).thenReturn("client-secret");
		when(lineReader.readLine("자동매매 LLM: ")).thenReturn("CHATGPT");
		when(lineReader.readLine("CHATGPT API key: ", '*')).thenReturn("api-key");
		when(lineReader.readLine("모델: ")).thenReturn("gpt-5");
		when(findConfigurationUseCase.findLatestBrokerCredential("TOSS")).thenReturn(broker());

		runner.run(new DefaultApplicationArguments());

		verify(manageCustomerUseCase).registerBroker(any());
		verify(manageCustomerUseCase).registerLlm(any());
		verify(manageCustomerUseCase).changeAutoTradingLlm(any());
		verify(terminal.writer()).println("1. EMAIL: 미등록");
		verify(terminal.writer()).println("2. 증권사 토큰: 미등록");
		verify(terminal.writer()).println("3. LLM: 미등록");
	}

	@Test
	void 필수_설정이_서로_다른_고객이면_누락된_설정을_등록한다() {
		final ObjectId anotherCustomerId = ObjectId.of("CUST-CSTM-20260823000000-bbbbbbbbbbb");
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(anotherCustomerId, "CHATGPT")));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT"))
			.thenReturn(Optional.of(new LlmSettingResult(anotherCustomerId, "CHATGPT", "api-key", "gpt-5")));
		when(lineReader.readLine("자동매매 LLM: ")).thenReturn("CHATGPT");
		when(lineReader.readLine("CHATGPT API key: ", '*')).thenReturn("api-key");
		when(lineReader.readLine("모델: ")).thenReturn("gpt-5");

		runner.run(new DefaultApplicationArguments());

		verify(manageCustomerUseCase).registerLlm(any());
		verify(manageCustomerUseCase).changeAutoTradingLlm(any());
		verify(manageCustomerUseCase, never()).registerCustomer(any());
		verify(manageCustomerUseCase, never()).registerBroker(any());
	}

	@Test
	void 이메일만_등록되어_있으면_증권사와_LLM을_등록한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting()).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findLlmSetting("CHATGPT")).thenReturn(Optional.empty());
		when(lineReader.readLine("Toss client ID: ")).thenReturn("client-id");
		when(lineReader.readLine("Toss client secret: ", '*')).thenReturn("client-secret");
		when(lineReader.readLine("자동매매 LLM: ")).thenReturn("CHATGPT");
		when(lineReader.readLine("CHATGPT API key: ", '*')).thenReturn("api-key");
		when(lineReader.readLine("모델: ")).thenReturn("gpt-5");
		when(findConfigurationUseCase.findLatestBrokerCredential("TOSS")).thenReturn(broker());

		runner.run(new DefaultApplicationArguments());

		verify(manageCustomerUseCase, never()).registerCustomer(any());
		verify(manageCustomerUseCase).registerBroker(any());
		verify(manageCustomerUseCase).registerLlm(any());
		verify(terminal.writer()).println("1. EMAIL: 등록됨");
		verify(terminal.writer()).println("2. 증권사 토큰: 미등록");
		verify(terminal.writer()).println("3. LLM: 미등록");
	}

	private BrokerCredentialResult broker() {
		return new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "client-id", "client-secret");
	}

	private CustomerResult customer() {
		return new CustomerResult(CUSTOMER_ID, "customer@example.com", java.util.List.of(), java.util.List.of());
	}

	private LlmSettingResult llm() {
		return new LlmSettingResult(CUSTOMER_ID, "CHATGPT", "api-key", "gpt-5");
	}
}
