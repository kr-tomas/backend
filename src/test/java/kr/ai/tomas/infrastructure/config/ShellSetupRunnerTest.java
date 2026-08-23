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
	void 필수_설정이_있으면_입력을_요청하지_않는다() {
		when(findConfigurationUseCase.findBrokerCredential("TOSS"))
			.thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT"))
			.thenReturn(Optional.of(llm()));

		runner.run(new DefaultApplicationArguments());

		verifyNoInteractions(manageCustomerUseCase, lineReader, terminal);
	}

	@Test
	void 필수_설정이_없으면_입력받아_등록한다() {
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
	}

	@Test
	void 필수_설정이_서로_다른_고객이면_누락된_설정을_등록한다() {
		final ObjectId anotherCustomerId = ObjectId.of("CUST-CSTM-20260823000000-bbbbbbbbbbb");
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

	private BrokerCredentialResult broker() {
		return new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "client-id", "client-secret");
	}

	private LlmSettingResult llm() {
		return new LlmSettingResult(CUSTOMER_ID, "CHATGPT", "api-key", "gpt-5");
	}
}
