package kr.ai.tomas.agent.application.service;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import kr.ai.tomas.agent.application.port.out.LlmPort;
import kr.ai.tomas.agent.domain.exception.AgentException;
import kr.ai.tomas.agent.domain.type.LlmProvider;

/** 등록된 LLM 프로바이더 구현체를 조회합니다. */
@Component
public class LlmProviderRegistry {
	private final Map<LlmProvider, LlmPort> llmPorts;

	/** Spring에 등록된 {@link LlmPort} 구현체를 프로바이더 기준의 불변 Map으로 구성합니다. */
	public LlmProviderRegistry(final List<LlmPort> registeredLlmPorts) {
		this.llmPorts = registeredLlmPorts.stream()
			.collect(Collectors.toUnmodifiableMap(LlmPort::provider, Function.identity()));
	}

	/** 프로바이더와 일치하는 LLM 포트를 반환합니다. */
	public LlmPort resolve(final LlmProvider provider) {
		final LlmPort llmPort = llmPorts.get(provider);
		if (llmPort == null) {
			throw new AgentException(UNSUPPORTED_LLM_PROVIDER);
		}
		return llmPort;
	}
}