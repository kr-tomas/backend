package kr.ai.tomas.infrastructure.config;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.jline.terminal.Terminal;
import org.jline.terminal.impl.DumbTerminal;
import org.jline.reader.LineReader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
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
	private final ShellCustomerContext shellCustomerContext = new ShellCustomerContext();
	private final LineReader lineReader = mock(LineReader.class);
	private final ByteArrayOutputStream output = new ByteArrayOutputStream();
	private final Terminal terminal = dumbTerminal(output);
	private final ShellSetupRunner runner =
		new ShellSetupRunner(findConfigurationUseCase, manageCustomerUseCase, shellCustomerContext, lineReader, terminal);

	@Test
	void 필수_설정이_있으면_등록_상태만_출력한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "TOSS")).thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findAutoTradingSetting(CUSTOMER_ID))
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(findConfigurationUseCase.findLlmSetting(CUSTOMER_ID, "CHATGPT")).thenReturn(Optional.of(llm()));

		runner.run(new DefaultApplicationArguments());

		assertThat(printed()).contains("Welcome back, 토마스!", "EMAIL", "증권사 토큰", "LLM", "등록됨")
			.doesNotContain("미등록", "등록 명령");
		assertThat(shellCustomerContext.customerId()).isEqualTo(CUSTOMER_ID);
		assertThat(shellCustomerContext.nickname()).isEqualTo("토마스");
	}

	@Test
	void 고객이_없으면_닉네임과_이메일을_입력받아_등록한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting(CUSTOMER_ID)).thenReturn(Optional.empty());
		when(lineReader.readLine("사용할 닉네임: ")).thenReturn("", " 토마스 ");
		when(lineReader.readLine("고객 이메일: ")).thenReturn("customer@example.com");
		when(manageCustomerUseCase.registerCustomer(any())).thenReturn(CUSTOMER_ID);

		runner.run(new DefaultApplicationArguments());

		verify(manageCustomerUseCase).registerCustomer(argThat(command ->
			command.nickname().equals("토마스") && command.emailAddress().equals("customer@example.com")));
		assertThat(printed()).contains("Welcome back, 토마스!", "미등록", "등록 명령",
			"customer broker-register", "customer llm-register");
		assertThat(shellCustomerContext.customerId()).isEqualTo(CUSTOMER_ID);
	}

	@Test
	void 이메일만_등록되어_있으면_대화형_등록_명령을_안내한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "TOSS")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findAutoTradingSetting(CUSTOMER_ID)).thenReturn(Optional.empty());

		runner.run(new DefaultApplicationArguments());

		verifyNoInteractions(lineReader, manageCustomerUseCase);
		assertThat(printed()).contains("EMAIL", "customer broker-register", "customer auto-trading-llm");
	}

	private String printed() {
		terminal.flush();
		return output.toString(StandardCharsets.UTF_8);
	}

	private static Terminal dumbTerminal(final ByteArrayOutputStream output) {
		try {
			return new DumbTerminal("test", "dumb", InputStream.nullInputStream(), output,
				StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private BrokerCredentialResult broker() {
		return new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "client-id", "client-secret");
	}

	private CustomerResult customer() {
		return new CustomerResult(CUSTOMER_ID, "토마스", "customer@example.com", List.of(), List.of());
	}

	private LlmSettingResult llm() {
		return new LlmSettingResult(CUSTOMER_ID, "CHATGPT", "api-key", "gpt-5");
	}
}
