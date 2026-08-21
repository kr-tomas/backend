package kr.ai.tomas.notification.domain.email;

import java.util.Locale;

/** DB에 저장할 마스킹된 이메일 로컬 파트와 분리된 도메인입니다. */
public record MaskedEmailAddress(String localPart, String domain) {
	private static final int VISIBLE_LOCAL_LENGTH = 4;

	/** 검증된 이메일 주소를 앞 네 글자만 노출하는 저장 값으로 변환합니다. */
	public static MaskedEmailAddress from(final EmailAddress emailAddress) {
		final String[] parts = emailAddress.value().split("@", 2);
		final int visibleLength = Math.min(parts[0].length(), VISIBLE_LOCAL_LENGTH);
		final String maskedLocalPart = parts[0].substring(0, visibleLength)
			+ "*".repeat(parts[0].length() - visibleLength);
		return new MaskedEmailAddress(maskedLocalPart, parts[1].toLowerCase(Locale.ROOT));
	}
}
