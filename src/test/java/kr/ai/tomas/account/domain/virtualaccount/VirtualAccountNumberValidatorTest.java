package kr.ai.tomas.account.domain.virtualaccount;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.InstitutionCode;

class VirtualAccountNumberValidatorTest {

	private static final String SUBJECT_CODE = "12";
	private static final InstitutionCode INSTITUTION_CODE = InstitutionCode.KIWOOM;

	@Test
	@DisplayName("유효한 가상계좌번호이면 예외가 발생하지 않는다")
	void validateWhenAccountNumberIsValid() {
		/* given */
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);

		/* when, then */
		assertThatCode(() -> VirtualAccountNumberValidator.validate(accountNumber)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("계좌번호가 null이면 형식 오류 예외가 발생한다")
	void validateWhenAccountNumberIsNull() {
		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(null))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID.getCode());
	}

	@Test
	@DisplayName("계좌번호가 공백이면 형식 오류 예외가 발생한다")
	void validateWhenAccountNumberIsBlank() {
		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate("   "))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID.getCode());
	}

	@Test
	@DisplayName("계좌번호가 20자를 초과하면 예외가 발생한다")
	void validateWhenAccountNumberTooLong() {
		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate("264-12-0123456789-ACDEFH-0"))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_TOO_LONG.getCode());
	}

	@Test
	@DisplayName("기관코드가 숫자 3자리가 아니면 예외가 발생한다")
	void validateWhenInstitutionCodeInvalid() {
		final String accountNumber = replaceInstitutionCode(
			VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE), "26A");

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("과목코드가 숫자 2자리가 아니면 예외가 발생한다")
	void validateWhenSubjectCodeInvalid() {
		final String accountNumber = replaceSubjectCode(
			VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE), "1A");

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("일련번호에 허용되지 않은 문자가 포함되면 예외가 발생한다")
	void validateWhenSerialNumberInvalid() {
		final String accountNumber = replaceSerialNumber(
			VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE), "1234567B");

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_CHARACTER_INVALID.getCode());
	}

	@Test
	@DisplayName("검증번호가 숫자 1자리가 아니면 형식 오류 예외가 발생한다")
	void validateWhenVerificationDigitLengthInvalid() {
		final String accountNumber = replaceVerificationDigit(
			VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE), "12");

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID.getCode());
	}

	@Test
	@DisplayName("검증번호가 숫자가 아니면 형식 오류 예외가 발생한다")
	void validateWhenVerificationDigitNotDigit() {
		final String accountNumber = replaceVerificationDigit(
			VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE), "A");

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_FORMAT_INVALID.getCode());
	}

	@Test
	@DisplayName("검증번호가 계산값과 다르면 검증 실패 예외가 발생한다")
	void validateWhenVerificationDigitMismatch() {
		final String generated = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);
		final String actualDigit = generated.substring(generated.length() - 1);
		final String wrongDigit = String.valueOf((Integer.parseInt(actualDigit) + 1) % 10);
		final String accountNumber = replaceVerificationDigit(generated, wrongDigit);

		assertThatThrownBy(() -> VirtualAccountNumberValidator.validate(accountNumber))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_FAILED.getCode());
	}

	@Test
	@DisplayName("유효한 계좌번호이면 isValid가 true를 반환한다")
	void isValidWhenAccountNumberIsValid() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);

		assertThat(VirtualAccountNumberValidator.isValid(accountNumber)).isTrue();
	}

	@Test
	@DisplayName("유효하지 않은 계좌번호이면 isValid가 false를 반환한다")
	void isValidWhenAccountNumberIsInvalid() {
		assertThat(VirtualAccountNumberValidator.isValid(null)).isFalse();
	}

	@Test
	@DisplayName("과목코드와 일련번호로 검증번호를 계산한다")
	void calculateVerificationDigit() {
		final String serialNumber = "12345678";

		final int digit = VirtualAccountNumberValidator.calculateVerificationDigit(SUBJECT_CODE, serialNumber);

		assertThat(digit).isBetween(0, 9);
	}

	@Test
	@DisplayName("검증번호 계산 시 과목코드가 숫자 2자리가 아니면 예외가 발생한다")
	void calculateVerificationDigitWhenSubjectCodeInvalid() {
		assertThatThrownBy(() -> VirtualAccountNumberValidator.calculateVerificationDigit("1A", "12345678"))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("검증번호 계산 시 일련번호에 허용되지 않은 문자가 포함되면 예외가 발생한다")
	void calculateVerificationDigitWhenSerialNumberInvalid() {
		assertThatThrownBy(
			() -> VirtualAccountNumberValidator.calculateVerificationDigit(SUBJECT_CODE, "1234567B"))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_VERIFICATION_CHARACTER_INVALID.getCode());
	}

	private static String replaceInstitutionCode(final String accountNumber, final String institutionCode) {
		final String[] parts = accountNumber.split("-");
		return "%s-%s-%s-%s".formatted(institutionCode, parts[1], parts[2], parts[3]);
	}

	private static String replaceSubjectCode(final String accountNumber, final String subjectCode) {
		final String[] parts = accountNumber.split("-");
		return "%s-%s-%s-%s".formatted(parts[0], subjectCode, parts[2], parts[3]);
	}

	private static String replaceSerialNumber(final String accountNumber, final String serialNumber) {
		final String[] parts = accountNumber.split("-");
		return "%s-%s-%s-%s".formatted(parts[0], parts[1], serialNumber, parts[3]);
	}

	private static String replaceVerificationDigit(final String accountNumber, final String verificationDigit) {
		final String[] parts = accountNumber.split("-");
		return "%s-%s-%s-%s".formatted(parts[0], parts[1], parts[2], verificationDigit);
	}
}
