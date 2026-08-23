package kr.ai.tomas.trading.adapter.out.agent;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.DefaultResourceLoader;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.trading.adapter.out.agent.config.TradingAdvisorProperties;
import kr.ai.tomas.trading.application.command.TradingAdviceCommand;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.TradingAction;

class AgentTradingAdvisorAdapterTest {
	private final ManageAgentUseCase manageAgentUseCase = mock(ManageAgentUseCase.class);

	private final AgentTradingAdvisorAdapter adapter = adapter("classpath:prompts/trading-advice.md");

	@Test
	void 매매_판단을_요청하면_한_단어_응답을_매매_판단으로_변환한다() {
		/* given */
		when(manageAgentUseCase.startSession()).thenReturn(ObjectId.of("AGNT-SESS-20260821000000-aaaaaaaaaaa"));
		when(manageAgentUseCase.sendMessage(any())).thenReturn(reply("BUY"));

		/* when */
		final TradingAction action = adapter.advise(command());

		/* then */
		assertThat(action).isEqualTo(TradingAction.BUY);
	}

	@Test
	void 매매_판단을_요청하면_한_단어만_응답하도록_지시한_프롬프트를_전달한다() {
		/* given */
		when(manageAgentUseCase.startSession()).thenReturn(ObjectId.of("AGNT-SESS-20260821000000-aaaaaaaaaaa"));
		when(manageAgentUseCase.sendMessage(any())).thenReturn(reply("HOLD"));

		/* when */
		adapter.advise(command());

		/* then */
		final ArgumentCaptor<ManageAgentCommand.SendMessage> captor =
			ArgumentCaptor.forClass(ManageAgentCommand.SendMessage.class);
		verify(manageAgentUseCase).sendMessage(captor.capture());
		assertThat(captor.getValue().provider()).isEqualTo(LlmProvider.CHATGPT);
		assertThat(captor.getValue().content())
			.contains("BUY, SELL, HOLD 중 한 단어만 출력")
			.contains("삼성전자(005930)")
			.contains("공포탐욕지수 50(NEUTRAL)");
	}

	@Test
	void 프롬프트_파일을_읽지_못하면_예외가_발생한다() {
		/* given */
		final AgentTradingAdvisorAdapter adapter = adapter("classpath:prompts/not-exists.md");

		/* when & then */
		assertThatThrownBy(() -> adapter.advise(command()))
			.isInstanceOf(TradingException.class)
			.hasMessage(TradingErrorCode.TRADING_PROMPT_UNREADABLE.getMessage());
	}

	private AgentTradingAdvisorAdapter adapter(final String promptLocation) {
		return new AgentTradingAdvisorAdapter(manageAgentUseCase, new DefaultResourceLoader(),
			new TradingAdvisorProperties(promptLocation));
	}

	private TradingAdviceCommand command() {
		return TradingAdviceCommand.builder()
			.provider(LlmProvider.CHATGPT)
			.symbol("005930")
			.name("삼성전자")
			.currency(Currency.KRW)
			.lastPrice(new BigDecimal("70000"))
			.quantity(new BigDecimal("3"))
			.averagePurchasePrice(new BigDecimal("65000"))
			.profitLossRate(new BigDecimal("7.69"))
			.macroeconomicSummary("공포탐욕지수 50(NEUTRAL)")
			.build();
	}

	private AgentMessageResult reply(final String content) {
		return AgentMessageResult.builder()
			.role(MessageRole.ASSISTANT)
			.content(content)
			.provider(LlmProvider.CHATGPT)
			.createdAt(Instant.EPOCH)
			.build();
	}
}
