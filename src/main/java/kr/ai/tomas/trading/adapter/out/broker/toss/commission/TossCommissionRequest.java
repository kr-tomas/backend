package kr.ai.tomas.trading.adapter.out.broker.toss.commission;

/**
 * 토스증권 매매 수수료 API 호출에 필요한 인증과 계좌 조회 조건을 묶습니다.
 *
 * @param accessToken API 인증 토큰
 * @param accountSequence 조회할 계좌 순번
 */
public record TossCommissionRequest(String accessToken, int accountSequence) {
}
