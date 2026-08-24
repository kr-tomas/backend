package kr.ai.tomas.infrastructure.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.jline.terminal.Terminal;
import org.jline.terminal.impl.DumbTerminal;
import org.jline.utils.AttributedString;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.application.port.in.CountAccountUseCase;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

class StatusShellTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private final FindCustomerConfigurationUseCase findConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);
	private final FindCustomerUseCase findCustomerUseCase = mock(FindCustomerUseCase.class);
	private final CountAccountUseCase countAccountUseCase = mock(CountAccountUseCase.class);
	private final ShellCustomerContext shellCustomerContext = new ShellCustomerContext();
	private final StatusShell statusShell =
		new StatusShell(findConfigurationUseCase, findCustomerUseCase, countAccountUseCase,
			shellCustomerContext, dumbTerminal());

	@Test
	void 현재_설정_상태와_누락된_설정_명령을_출력한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findCustomerUseCase.findCustomer(CUSTOMER_ID)).thenReturn(customer());
		when(findConfigurationUseCase.findLlmSetting(CUSTOMER_ID, "CHATGPT")).thenReturn(Optional.of(llm()));
		when(findConfigurationUseCase.findAutoTradingSetting(CUSTOMER_ID))
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(countAccountUseCase.countBrokerageAccounts(CUSTOMER_ID)).thenReturn(2L);

		final String output = statusShell.status();

		assertThat(output)
			.contains("TOMAS 설정 상태", "토마스", "EMAIL", "TOSS", "KIWOOM", "CHATGPT", "CLAUDE",
				"MACROECONOMIC_REPORT", "2개", "등록됨", "미등록", "customer llm-register")
			.doesNotContain("client-id", "client-secret", "api-key", "1234567890");
		assertThat(output.lines().map(StatusShellTest::displayWidth).distinct()).hasSize(1);
	}

	private static int displayWidth(final String line) {
		return new AttributedString(line.replaceAll("\u001b\\[[0-9;]*m|\u001b\\([0B]", "")).columnLength();
	}

	private static Terminal dumbTerminal() {
		try {
			return new DumbTerminal("test", "dumb", InputStream.nullInputStream(), OutputStream.nullOutputStream(),
				StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private CustomerResult customer() {
		return new CustomerResult(CUSTOMER_ID, "토마스", "customer@example.com",
			List.of(new CustomerResult.Broker("TOSS")),
			List.of(new CustomerResult.ScheduledJob(ScheduledJobType.MACROECONOMIC_REPORT, true)));
	}

	private BrokerCredentialResult broker() {
		return new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "client-id", "client-secret");
	}

	private LlmSettingResult llm() {
		return new LlmSettingResult(CUSTOMER_ID, "CHATGPT", "api-key", "gpt-5");
	}
}
