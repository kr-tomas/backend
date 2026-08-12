package kr.ai.tomas.trading.adapter.out.broker.toss;

/**
 * 계좌 기반 토스증권 API 호출에 공통으로 필요한 인증 정보입니다.
 *
 * <p>계좌번호 대신 계좌 순번만 전달해 로그와 이벤트 이력에 계좌번호가 남지 않도록 합니다.
 *
 * @param accessToken 토스증권 액세스 토큰
 * @param accountSequence 계좌 순번
 */
public record TossAccountScopedRequest(String accessToken, int accountSequence) {
}
