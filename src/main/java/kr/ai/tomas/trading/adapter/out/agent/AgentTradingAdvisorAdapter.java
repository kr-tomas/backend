package kr.ai.tomas.trading.adapter.out.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.core.io.ResourceLoader;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.adapter.out.agent.config.TradingAdvisorProperties;
import kr.ai.tomas.trading.application.command.TradingAdviceCommand;
import kr.ai.tomas.trading.application.port.out.TradingAdvisorPort;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.TradingAction;
import lombok.RequiredArgsConstructor;

/**
 * AI 에이전트에게 종목별 매매 판단을 요청하는 어댑터입니다.
 *
 * <p>프롬프트는 {@code trading.auto-trading.prompt-location} 파일을 매 요청마다 다시 읽으므로,
 * 실행 중 파일을 교체하면 다음 판단부터 교체된 프롬프트가 사용됩니다.
 */
@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class AgentTradingAdvisorAdapter implements TradingAdvisorPort {
	private final ManageAgentUseCase manageAgentUseCase;
	private final ResourceLoader resourceLoader;
	private final TradingAdvisorProperties properties;

	@Override
	public TradingAction advise(final TradingAdviceCommand command) {
		final AgentMessageResult reply = manageAgentUseCase.sendMessage(ManageAgentCommand.SendMessage.builder()
			.sessionId(manageAgentUseCase.startSession())
			.content(toPrompt(command))
			.provider(properties.provider())
			.build());
		return TradingAction.from(reply.content());
	}

	/** 프롬프트 파일의 치환자를 매매 판단 근거로 채웁니다. */
	private String toPrompt(final TradingAdviceCommand command) {
		String prompt = readPromptTemplate();
		for (final Map.Entry<String, String> placeholder : toPlaceholders(command).entrySet()) {
			prompt = prompt.replace(placeholder.getKey(), placeholder.getValue());
		}
		return prompt;
	}

	/** 설정된 위치에서 프롬프트 파일을 읽습니다. */
	private String readPromptTemplate() {
		try {
			return resourceLoader.getResource(properties.promptLocation())
				.getContentAsString(StandardCharsets.UTF_8);
		} catch (final IOException exception) {
			throw new TradingException(TradingErrorCode.TRADING_PROMPT_UNREADABLE);
		}
	}

	/** 프롬프트 치환자와 매매 판단 근거를 짝지어 반환합니다. */
	private Map<String, String> toPlaceholders(final TradingAdviceCommand command) {
		return Map.of(
			"{symbol}", String.valueOf(command.symbol()),
			"{name}", String.valueOf(command.name()),
			"{currency}", String.valueOf(command.currency()),
			"{lastPrice}", String.valueOf(command.lastPrice()),
			"{quantity}", String.valueOf(command.quantity()),
			"{averagePurchasePrice}", String.valueOf(command.averagePurchasePrice()),
			"{profitLossRate}", String.valueOf(command.profitLossRate()),
			"{macroeconomicSummary}", String.valueOf(command.macroeconomicSummary())
		);
	}
}
