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
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.AutoTradingSettingResult;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;
import kr.ai.tomas.customer.application.result.LlmSettingResult;
import kr.ai.tomas.customer.domain.type.ScheduledJobType;

class StatusShellTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private final FindCustomerConfigurationUseCase findConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);
	private final CountAccountUseCase countAccountUseCase = mock(CountAccountUseCase.class);
	private final StatusShell statusShell =
		new StatusShell(findConfigurationUseCase, countAccountUseCase, dumbTerminal());

	@Test
	void 현재_설정_상태와_누락된_설정_명령을_출력한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT")).thenReturn(Optional.of(llm()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(countAccountUseCase.countBrokerageAccounts()).thenReturn(2L);

		final String output = statusShell.status();

		assertThat(output)
			.contains("TOMAS 설정 상태", "토마스", "EMAIL", "TOSS", "KIWOOM", "CHATGPT", "CLAUDE",
				"MACROECONOMIC_REPORT", "2개", "등록됨", "미등록", "customer llm-register")
			.doesNotContain("client-id", "client-secret", "api-key", "1234567890");
		assertThat(output.lines().map(StatusShellTest::displayWidth).distinct()).hasSize(1);
	}

	@Test
	void 고객이_없으면_고객_등록_명령을_안내한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.empty());

		assertThat(statusShell.status()).contains("TOMAS 설정 상태", "고객", "미등록",
			"등록 명령", "customer register");
		verifyNoInteractions(countAccountUseCase);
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
