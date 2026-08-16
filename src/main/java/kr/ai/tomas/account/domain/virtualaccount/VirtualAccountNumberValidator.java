package kr.ai.tomas.account.domain.virtualaccount;

import java.util.regex.Pattern;

import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class VirtualAccountNumberValidator {

	private static final String SERIAL_CHARACTERS = "0123456789ACDEFHJKMNPRTUVWXY";
	private static final int[] WEIGHTS = {
		2, 3, 5, 7, 11,
		13, 17, 19, 23, 29
	};
	private static final Pattern SERIAL_NUMBER_PATTERN = Pattern.compile("[" + SERIAL_CHARACTERS + "]{8}");
	private static final int INSTITUTION_CODE_END_INDEX = 3;
	private static final int SUBJECT_CODE_END_INDEX = INSTITUTION_CODE_END_INDEX + 2;
	private static final int SERIAL_CODE_END_INDEX = SUBJECT_CODE_END_INDEX + 8;

	public static void validate(final String accountNumber) {
		if (accountNumber == null || accountNumber.isBlank()) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID);
		}

		if (accountNumber.length() > 20) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_TOO_LONG);
		}

		String removeHyphen = accountNumber.replace("-", "");
		final String institutionCode = removeHyphen.substring(0, INSTITUTION_CODE_END_INDEX);
		final String subjectCode = removeHyphen.substring(INSTITUTION_CODE_END_INDEX, SUBJECT_CODE_END_INDEX);
		final String serialNumber = removeHyphen.substring(SUBJECT_CODE_END_INDEX, SERIAL_CODE_END_INDEX);
		final String verificationDigit = removeHyphen.substring(SERIAL_CODE_END_INDEX);

		validateInstitutionCode(institutionCode);
		validateSubjectCode(subjectCode);
		validateSerialNumber(serialNumber);
		validateVerificationDigit(verificationDigit);

		final int expectedVerificationDigit = calculateVerificationDigit(subjectCode, serialNumber);
		final int actualVerificationDigit = verificationDigit.charAt(0) - '0';

		if (actualVerificationDigit != expectedVerificationDigit) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_FAILED);
		}
	}

	public static boolean isValid(final String accountNumber) {
		try {
			validate(accountNumber);
			return true;
		} catch (final AccountException exception) {
			return false;
		}
	}

	private static void validateInstitutionCode(final String institutionCode) {
		if (!institutionCode.matches("\\d{3}")) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID);
		}
	}

	private static void validateSubjectCode(final String subjectCode) {
		if (!subjectCode.matches("\\d{2}")) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID);
		}
	}

	private static void validateSerialNumber(final String serialNumber) {
		if (!SERIAL_NUMBER_PATTERN.matcher(serialNumber).matches()) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_CHARACTER_INVALID);
		}
	}

	private static void validateVerificationDigit(final String verificationDigit) {
		if (verificationDigit.length() != 1 || !Character.isDigit(verificationDigit.charAt(0))) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID);
		}
	}

	public static int calculateVerificationDigit(final String subjectCode, final String serialNumber) {
		validateSubjectCode(subjectCode);
		validateSerialNumber(serialNumber);

		final String target = subjectCode + serialNumber;
		int sum = 0;
		for (int index = 0; index < target.length(); index++) {
			final int value = Character.digit(target.charAt(index), 36);
			if (value < 0) {
				throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_CHARACTER_INVALID);
			}
			sum += value * WEIGHTS[index];
		}
		return sum % 10;
	}
}