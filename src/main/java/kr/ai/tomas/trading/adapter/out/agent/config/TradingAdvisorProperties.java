package kr.ai.tomas.trading.adapter.out.agent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import kr.ai.tomas.agent.domain.type.LlmProvider;

/**
 * trading.auto-trading 설정 영역에서 바인딩하는 매매 판단 요청 설정입니다.
 *
 * @param provider 매매 판단을 요청할 LLM 프로바이더
 * @param promptLocation 매매 판단 프롬프트 파일 위치(Spring Resource 표기)
 */
@ConfigurationProperties(prefix = "trading.auto-trading")
public record TradingAdvisorProperties(
	LlmProvider provider,
	String promptLocation
) {
}
