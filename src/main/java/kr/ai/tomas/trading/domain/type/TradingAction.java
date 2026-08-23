package kr.ai.tomas.trading.domain.type;

import java.util.Arrays;
import java.util.Locale;

/** AI 에이전트가 내린 종목별 매매 판단입니다. */
public enum TradingAction {
	BUY,
	SELL,
	HOLD;

	/**
	 * 에이전트 응답에서 매매 판단 단어를 추출합니다.
	 *
	 * <p>판단 단어를 찾지 못하면 매매하지 않는 {@link #HOLD}로 처리합니다.
	 *
	 * @param reply 에이전트 응답 원문
	 * @return 추출된 매매 판단
	 */
	public static TradingAction from(final String reply) {
		if (reply == null || reply.isBlank()) {
			return HOLD;
		}

		final String normalizedReply = reply.trim().toUpperCase(Locale.ROOT);
		return Arrays.stream(values())
			.filter(action -> normalizedReply.contains(action.name()))
			.findFirst()
			.orElse(HOLD);
	}
}
