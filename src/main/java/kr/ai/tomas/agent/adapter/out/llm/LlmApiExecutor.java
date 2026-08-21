package kr.ai.tomas.agent.adapter.out.llm;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.agent.adapter.out.llm.error.LlmErrorTranslator;
import lombok.RequiredArgsConstructor;

/** LLM 프로바이더 Client 마다 반복되는 호출 실패 처리와 응답 본문 검증을 한곳에서 수행합니다. */
@Component
@RequiredArgsConstructor
public class LlmApiExecutor {
	private final LlmErrorTranslator errorTranslator;

	/**
	 * LLM 프로바이더 API를 호출하고 응답 본문을 반환합니다.
	 *
	 * @param call LLM 프로바이더 API 호출
	 * @param <T> 응답 본문 타입
	 * @return LLM 프로바이더 API 응답 본문
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.agent.domain.exception.AgentException LLM 프로바이더 API 호출이 실패한 경우
	 */
	public <T> T execute(final Supplier<ResponseEntity<T>> call) {
		try {
			return Objects.requireNonNull(call.get().getBody());
		} catch (final RestClientException exception) {
			throw errorTranslator.translate(exception);
		}
	}
}
