package kr.ai.tomas.agent.adapter.in.api;

import java.time.Instant;
import java.util.List;

import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.application.result.AgentSessionResult;
import kr.ai.tomas.agent.domain.type.MessageRole;

public final class AgentResponse {
	private AgentResponse() {
	}

	public record SessionCreated(String sessionId) {
	}

	public record Message(MessageRole role, String content, String provider, Instant createdAt) {
		/**
		 * 애플리케이션 메시지 결과를 API 응답으로 변환합니다.
		 *
		 * @param result 메시지 결과
		 * @return 변환된 메시지 API 응답
		 */
		public static Message from(final AgentMessageResult result) {
			return new Message(
				result.role(),
				result.content(),
				result.provider() == null ? null : result.provider().name(),
				result.createdAt()
			);
		}
	}

	public record SessionDetail(String sessionId, List<Message> messages) {
		/**
		 * 애플리케이션 세션 조회 결과를 API 응답으로 변환합니다.
		 *
		 * @param result 세션 조회 결과
		 * @return 변환된 세션 조회 API 응답
		 */
		public static SessionDetail from(final AgentSessionResult result) {
			return new SessionDetail(
				result.sessionId().value(),
				result.messages().stream().map(Message::from).toList()
			);
		}
	}
}
