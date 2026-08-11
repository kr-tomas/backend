package kr.ai.tomas.email.domain;

import static kr.ai.tomas.email.domain.exception.EmailErrorCode.*;

import java.util.regex.Pattern;

import kr.ai.tomas.email.domain.exception.EmailException;

public record EmailAddress(String value) {
	private static final Pattern EMAIL_PATTERN = Pattern.compile(
		"^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
			+ "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

	public EmailAddress {
		if (value == null || !EMAIL_PATTERN.matcher(value.strip()).matches()) {
			throw new EmailException(EMAIL_ADDRESS_INVALID);
		}
		value = value.strip();
	}
}
