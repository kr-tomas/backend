package kr.ai.tomas.agent.adapter.in.api;

public final class AgentRequest {
	private AgentRequest() {
	}

	public record SendMessage(String content, String provider) {
	}
}
