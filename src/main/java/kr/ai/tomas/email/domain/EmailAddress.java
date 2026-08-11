package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.regex.Pattern;

import kr.ai.tomas.email.domain.exception.EmailException;

/**
 * 형식이 검증된 수신 이메일 주소입니다.
 *
 * @param value 이메일 주소 문자열
 */
public record EmailAddress(String value) {
	private static final Pattern EMAIL_PATTERN = Pattern.compile(
		"^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
			+ "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

	/**
	 * 이메일 주소의 앞뒤 공백을 제거하고 주소 형식을 검증합니다.
	 *
	 * @param value 검증할 이메일 주소 문자열
	 * @throws EmailException 이메일 주소가 없거나 형식이 올바르지 않은 경우
	 */
	public EmailAddress {
		if (value == null || !EMAIL_PATTERN.matcher(value.strip()).matches()) {
			throw new EmailException(EMAIL_ADDRESS_INVALID);
		}
		value = value.strip();
	}
}
