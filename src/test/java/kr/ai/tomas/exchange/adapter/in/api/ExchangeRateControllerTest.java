package kr.ai.tomas.exchange.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import kr.ai.tomas.exchange.application.service.FindExchangeRateServiceTest;

class ExchangeRateControllerTest {
	@Test
	void 환율을_API로_반환한다() throws Exception {
		/* given */
		final FindExchangeRateUseCase useCase = mock(FindExchangeRateUseCase.class);
		when(useCase.findExchangeRate(any())).thenReturn(FindExchangeRateServiceTest.rate());

		/* when & then */
		MockMvcBuilders.standaloneSetup(new ExchangeRateController(useCase)).build()
			.perform(get("/api/v1/exchange-rates"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.baseCurrency").value("USD"))
			.andExpect(jsonPath("$.quoteCurrency").value("KRW"))
			.andExpect(jsonPath("$.convertedAmount").value(1417.40))
			.andExpect(jsonPath("$.provider").value("NAVER"));
		verify(useCase).findExchangeRate(argThat(command -> command.amount().intValueExact() == 1));
	}
}
