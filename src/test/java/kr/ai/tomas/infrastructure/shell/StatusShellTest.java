package kr.ai.tomas.infrastructure.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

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
	private final StatusShell statusShell = new StatusShell(findConfigurationUseCase, countAccountUseCase);

	@Test
	void 현재_설정_상태와_누락된_설정_명령을_출력한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.of(customer()));
		when(findConfigurationUseCase.findBrokerCredential("TOSS")).thenReturn(Optional.of(broker()));
		when(findConfigurationUseCase.findLlmSetting("CHATGPT")).thenReturn(Optional.of(llm()));
		when(findConfigurationUseCase.findAutoTradingSetting())
			.thenReturn(Optional.of(new AutoTradingSettingResult(CUSTOMER_ID, "CHATGPT")));
		when(countAccountUseCase.countBrokerageAccounts()).thenReturn(2L);

		assertThat(statusShell.status())
			.contains("고객: 토마스", "EMAIL: 등록됨", "- TOSS: 등록됨", "- KIWOOM: 미등록",
				"- CHATGPT: 등록됨", "- CLAUDE: 미등록", "자동매매 LLM: CHATGPT", "등록 계좌: 2개",
				"- MACROECONOMIC_REPORT: 등록됨", "- LLM: customer llm-register")
			.doesNotContain("client-id", "client-secret", "api-key", "1234567890");
	}

	@Test
	void 고객이_없으면_고객_등록_명령을_안내한다() {
		when(findConfigurationUseCase.findLatestCustomer()).thenReturn(Optional.empty());

		assertThat(statusShell.status()).isEqualTo("고객: 미등록\n\n등록 명령\n- 고객: customer register");
		verifyNoInteractions(countAccountUseCase);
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
