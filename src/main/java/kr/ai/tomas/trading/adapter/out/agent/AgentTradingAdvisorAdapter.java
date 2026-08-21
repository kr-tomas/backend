package kr.ai.tomas.trading.adapter.out.agent;

import kr.ai.tomas.agent.application.command.ManageAgentCommand;
import kr.ai.tomas.agent.application.port.in.ManageAgentUseCase;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.command.TradingAdviceCommand;
import kr.ai.tomas.trading.application.port.out.TradingAdvisorPort;
import kr.ai.tomas.trading.domain.type.TradingAction;
import lombok.RequiredArgsConstructor;

/** AI 에이전트에게 종목별 매매 판단을 요청하는 어댑터입니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class AgentTradingAdvisorAdapter implements TradingAdvisorPort {
	private static final String PROMPT_TEMPLATE = """
		너는 주식 매매 판단만 담당하는 분석가다. 아래 정보를 근거로 이 종목을 지금 어떻게 할지 판단하라.
		반드시 BUY, SELL, HOLD 중 한 단어만 출력하고 다른 설명이나 문장은 절대 붙이지 마라.

		[종목] %s(%s), 거래 통화 %s
		[실시간 시세] 현재가 %s
		[보유] 수량 %s주, 평균 매입 단가 %s, 평가 손익률 %s%%
		[거시경제] %s""";

	private final ManageAgentUseCase manageAgentUseCase;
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

	/** 매매 판단 근거를 한 단어 응답만 허용하는 프롬프트로 변환합니다. */
	private String toPrompt(final TradingAdviceCommand command) {
		return PROMPT_TEMPLATE.formatted(
			command.name(),
			command.symbol(),
			command.currency(),
			command.lastPrice(),
			command.quantity(),
			command.averagePurchasePrice(),
			command.profitLossRate(),
			command.macroeconomicSummary()
		);
	}
}
