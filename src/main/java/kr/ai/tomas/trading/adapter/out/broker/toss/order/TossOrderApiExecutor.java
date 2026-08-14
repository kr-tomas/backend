package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/**
 * 토스증권 주문 API 호출을 실행합니다.
 *
 * <p>주문 API는 프로젝트에서 {@code @RetryableOperation}을 사용하지 않는 유일한 지점이다. 응답을 받지 못한
 * 주문은 증권사에 이미 접수되었을 가능성이 있어, 재시도 대신 {@link TradingErrorCode#ORDER_RESULT_UNCERTAIN}으로
 * 올린 뒤 주문 조회 API로 실제 상태를 확인하는 별도 절차를 거쳐야 한다. 같은 이유로 5xx 응답도 서버가 주문을 처리한
 * 이후 응답 직전에 실패했을 가능성을 배제할 수 없어 결과 불확실로 처리한다. 반면 4xx 응답은 증권사가 주문을
 * 명확히 거부한 것이므로 기존 {@link TossErrorTranslator}에 위임해 재시도 없이 확정된 오류 코드로 변환한다.
 */
@Component
@RequiredArgsConstructor
public class TossOrderApiExecutor {
	private final TossErrorTranslator errorTranslator;

	/**
	 * 토스증권 주문 API를 호출하고 응답 본문을 반환합니다.
	 *
	 * @param call 토스증권 주문 API 호출
	 * @param <T> 응답 본문 타입
	 * @return 토스증권 주문 API 응답 본문
	 * @throws TradingException 응답을 받지 못했거나(결과 불확실) 증권사가 요청을 거부한 경우
	 */
	public <T> T execute(final Supplier<ResponseEntity<T>> call) {
		try {
			return Objects.requireNonNull(call.get().getBody());
		} catch (final ResourceAccessException exception) {
			throw new TradingException(TradingErrorCode.ORDER_RESULT_UNCERTAIN, exception);
		} catch (final RestClientResponseException exception) {
			if (exception.getStatusCode().is5xxServerError()) {
				throw new TradingException(TradingErrorCode.ORDER_RESULT_UNCERTAIN, exception);
			}
			throw errorTranslator.translate(exception);
		} catch (final RestClientException exception) {
			throw errorTranslator.translate(exception);
		}
	}
}
