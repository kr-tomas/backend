package kr.ai.tomas.agent.adapter.out.persistence;

import java.util.List;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import kr.ai.tomas.agent.application.port.out.LlmPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;

/** 실제 외부 LLM API를 호출하지 않도록 고정 응답을 반환하는 테스트 전용 {@link LlmPort}입니다. */
@TestConfiguration
public class StubLlmPortTestConfig {
	private static final String STUB_REPLY = "테스트 응답입니다.";

	@Bean
	@Primary
	public LlmPort stubLlmPort() {
		return new LlmPort() {
			@Override
			public LlmProvider provider() {
				return LlmProvider.CHATGPT;
			}

			@Override
			public String generateReply(final List<AgentMessageResult> history, final String userMessage) {
				return STUB_REPLY;
			}
		};
	}
}
