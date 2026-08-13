package kr.ai.tomas.trading.adapter.out.broker.toss;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import lombok.RequiredArgsConstructor;

/**
 * 토스증권 API 호출의 실패 처리와 응답 본문 검증을 한곳에서 수행합니다.
 *
 * <p>Client 마다 반복되던 {@code try/catch}와 본문 널 검사를 모아 두어, 호출 실패 처리 흐름이 바뀌어도 이 클래스만 수정하면 됩니다.
 * 원인 예외를 보존한 채 트레이딩 예외로 변환하므로 재시도 판정의 상태 코드 탐색은 그대로 동작합니다.
 */
@Component
@RequiredArgsConstructor
public class TossApiExecutor {
	private final TossErrorTranslator errorTranslator;

	/**
	 * 토스증권 API를 호출하고 응답 본문을 반환합니다.
	 *
	 * @param call 토스증권 API 호출
	 * @param <T> 응답 본문 타입
	 * @return 토스증권 API 응답 본문
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	public <T> T execute(final Supplier<ResponseEntity<T>> call) {
		try {
			return Objects.requireNonNull(call.get().getBody());
		} catch (final RestClientException exception) {
			throw errorTranslator.translate(exception);
		}
	}
}
