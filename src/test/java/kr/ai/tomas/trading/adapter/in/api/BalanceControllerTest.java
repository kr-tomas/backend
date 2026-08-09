package kr.ai.tomas.trading.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.trading.adapter.in.api.account.BalanceController;
import kr.ai.tomas.trading.application.command.FindBalanceCommand;
import kr.ai.tomas.trading.application.port.in.FindBalanceUseCase;
import kr.ai.tomas.trading.application.result.BalanceResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class BalanceControllerTest {
	private MockMvc mockMvc;

	@Mock
	private FindBalanceUseCase findBalanceUseCase;

	/**
	 * 잔액 조회 Controller를 독립적으로 테스트할 수 있도록 MockMvc를 구성합니다.
	 */
	@BeforeEach
	void 테스트_환경을_구성한다() {
		mockMvc = MockMvcBuilders
			.standaloneSetup(new BalanceController(findBalanceUseCase))
			.build();
		log.info("잔액 조회 Controller 테스트 환경을 구성했습니다.");
	}

	/**
	 * 계좌 순번과 통화를 받아 토스증권 매수 가능 금액을 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	@DisplayName("토스증권 계좌의 매수 가능 금액을 반환한다")
	void 토스증권_계좌의_매수_가능_금액을_반환한다() throws Exception {
		/* given */
		FindBalanceCommand command = new FindBalanceCommand(Broker.TOSS, 1, Currency.KRW);
		BalanceResult result = new BalanceResult(Broker.TOSS, Currency.KRW, new BigDecimal("150000.00"));
		when(findBalanceUseCase.findBalance(command)).thenReturn(result);
		log.info("잔액 조회 API를 테스트합니다. accountSequence={}, currency={}",
			command.accountSequence(), command.currency());

		/* when & then */
		mockMvc.perform(get("/api/v1/account/balance")
				.param("accountSequence", "1")
				.param("currency", "KRW"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.broker.code").value("TOSS"))
			.andExpect(jsonPath("$.currency").value("KRW"))
			.andExpect(jsonPath("$.cashBuyingPower").value(150000.00));
		verify(findBalanceUseCase).findBalance(command);
		log.info("잔액 조회 API 응답을 검증했습니다. broker={}, currency={}, cashBuyingPower={}",
			result.broker(), result.currency(), result.cashBuyingPower());
	}
}
