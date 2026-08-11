package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

import kr.ai.tomas.common.currency.Currency;

/**
 * 토스증권 매수 가능 금액 API 호출에 필요한 인증과 계좌 조회 조건을 묶습니다.
 *
 * @param accessToken API 인증 토큰
 * @param accountSequence 조회할 계좌 순번
 * @param currency 조회할 통화
 */
public record TossBalanceRequest(String accessToken, int accountSequence, Currency currency) {
}
