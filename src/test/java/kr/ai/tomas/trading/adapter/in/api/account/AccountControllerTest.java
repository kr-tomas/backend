package kr.ai.tomas.trading.adapter.in.api.account;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.trading.application.command.FindAccountsCommand;
import kr.ai.tomas.trading.application.port.in.FindAccountsUseCase;
import kr.ai.tomas.trading.application.result.BrokerAccountsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class AccountControllerTest {
	private MockMvc mockMvc;

	@Mock
	private FindAccountsUseCase findAccountsUseCase;

	/**
	 * 계좌 조회 Controller를 독립적으로 테스트할 수 있도록 MockMvc를 구성합니다.
	 */
	@BeforeEach
	void 테스트_환경을_구성한다() {
		mockMvc = MockMvcBuilders
			.standaloneSetup(new AccountController(findAccountsUseCase))
			.build();
		log.info("계좌 조회 Controller 테스트 환경을 구성했습니다.");
	}

	/**
	 * 토스증권에서 사용 가능한 계좌 목록을 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	@DisplayName("토스증권 계좌 목록을 반환한다")
	void 토스증권_계좌_목록을_반환한다() throws Exception {
		/* given */
		FindAccountsCommand command = new FindAccountsCommand(Broker.TOSS);
		BrokerAccountsResult result = new BrokerAccountsResult(
			Broker.TOSS,
			List.of(new BrokerAccountsResult.BrokerAccount("12345678901", 1))
		);
		when(findAccountsUseCase.findAccounts(command)).thenReturn(result);
		log.info("계좌 목록 조회 API를 테스트합니다. broker={}, expectedAccountCount={}",
			command.broker(), result.account().size());

		/* when & then */
		mockMvc.perform(get("/api/v1/account")
				.param("broker", "toss"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.broker").value("TOSS"))
			.andExpect(jsonPath("$.accounts.length()").value(1))
			.andExpect(jsonPath("$.accounts[0].accountNumber").value("12345678901"))
			.andExpect(jsonPath("$.accounts[0].accountSequence").value(1));
		verify(findAccountsUseCase).findAccounts(command);
		log.info("계좌 목록 API 응답을 검증했습니다. accountCount={}", result.account().size());
	}
}
