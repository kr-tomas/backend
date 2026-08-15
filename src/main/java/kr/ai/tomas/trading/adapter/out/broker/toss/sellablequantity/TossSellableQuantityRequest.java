package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

import kr.ai.tomas.trading.domain.Symbol;

/**
 * 토스증권 매도 가능 수량 API 호출에 필요한 인증과 계좌 조회 조건을 묶습니다.
 *
 * @param accessToken API 인증 토큰
 * @param accountSequence 조회할 계좌 순번
 * @param symbol 조회할 종목 심볼
 */
public record TossSellableQuantityRequest(String accessToken, int accountSequence, Symbol symbol) {
}
