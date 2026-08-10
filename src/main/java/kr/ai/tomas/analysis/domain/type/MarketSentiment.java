package kr.ai.tomas.analysis.domain.type;

import java.util.Locale;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MarketSentiment {
	EXTREME_FEAR("극단적 공포"),
	FEAR("공포"),
	NEUTRAL("중립"),
	GREED("탐욕"),
	EXTREME_GREED("극단적 탐욕");

	private final String krName;

	/**
	 * 외부에서 전달된 시장 심리 문자열을 도메인 타입으로 변환합니다.
	 *
	 * @param value 시장 심리 문자열
	 * @return 시장 심리 타입
	 * @throws IllegalArgumentException 지원하지 않는 시장 심리 문자열인 경우
	 */
	public static MarketSentiment from(final String value) {
		return valueOf(value.trim().replace(' ', '_').toUpperCase(Locale.ROOT));
	}
}
