package kr.ai.tomas.agent.adapter.out.llm;

import java.util.List;

import kr.ai.tomas.agent.application.port.out.LlmPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;

/** 실제 LLM 프로바이더가 정해지기 전까지 고정 응답을 반환하는 스텁 구현체입니다. */
@Adapter(type = AdapterType.OUT)
public class StubLlmAdapter implements LlmPort {
	private static final String STUB_REPLY = "아직 LLM 프로바이더가 연결되지 않았습니다.";

	@Override
	public String generateReply(final List<AgentMessageResult> history, final String userMessage) {
		return STUB_REPLY;
	}
}
