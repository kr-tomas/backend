package kr.ai.tomas.account.domain.virtualaccount;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.InstitutionCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class VirtualAccountNumberGeneratorTest {

	private static final String SUBJECT_CODE = "12";
	private static final InstitutionCode INSTITUTION_CODE = InstitutionCode.KIWOOM;

	@Test
	@DisplayName("가상계좌번호를 정해진 형식으로 생성한다")
	void generateVirtualAccountNumber() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);
		assertThat(accountNumber).matches(INSTITUTION_CODE.getBankCode() + "-12-[0123456789ACDEFHJKMNPRTUVWXY]{8}-\\d");
	}

	@Test
	@DisplayName("생성된 가상계좌번호의 일련번호는 8자리이다")
	void serialNumberHasEightCharacters() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);
		final String[] parts = accountNumber.split("-");
		assertThat(parts[2]).hasSize(8);
	}

	@Test
	@DisplayName("일련번호에는 허용된 숫자와 영문 대문자만 포함된다")
	void serialNumberContainsOnlyAllowedCharacters() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);

		final String serialNumber = accountNumber.split("-")[2];

		assertThat(serialNumber).matches("[0123456789ACDEFHJKMNPRTUVWXY]{8}");
	}

	@Test
	@DisplayName("일련번호에는 숫자와 혼동하기 쉬운 영문자가 포함되지 않는다")
	void serialNumberDoesNotContainAmbiguousCharacters() {
		/*
		 * 랜덤 테스트이므로 한 번 생성해서 특정 문자가 없음을 확인하는 것보다
		 * 여러 번 생성해 허용 문자 집합을 검증한다.
		 */
		IntStream.range(0, 1_000)
			.mapToObj(index -> VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE))
			.map(accountNumber -> accountNumber.split("-")[2])
			.forEach(serialNumber ->
				assertThat(serialNumber).doesNotContain("B", "G", "I", "L", "O", "Q", "S", "Z"));
	}

	@Test
	@DisplayName("생성된 검증번호는 과목코드와 일련번호로 계산한 검증번호와 같다")
	void verificationDigitIsCorrect() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);

		final String[] parts = accountNumber.split("-");

		final String subjectCode = parts[1];
		final String serialNumber = parts[2];
		final int actualVerificationDigit = Integer.parseInt(parts[3]);

		final int expectedVerificationDigit =
			VirtualAccountNumberValidator.calculateVerificationDigit(subjectCode, serialNumber);
		assertThat(actualVerificationDigit).isEqualTo(expectedVerificationDigit);
	}

	@Test
	@DisplayName("생성한 가상계좌번호는 Validator 검증을 통과한다")
	void generatedAccountNumberIsValid() {
		final String accountNumber = VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, SUBJECT_CODE);
		assertThat(VirtualAccountNumberValidator.isValid(accountNumber)).isTrue();
	}

	@Test
	@DisplayName("과목코드가 null이면 예외가 발생한다")
	void throwExceptionWhenSubjectCodeIsNull() {
		assertThatThrownBy(() -> VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, null))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("과목코드가 숫자 2자리가 아니면 예외가 발생한다")
	void throwExceptionWhenSubjectCodeIsInvalid() {
		assertThatThrownBy(() -> VirtualAccountNumberGenerator.generate(INSTITUTION_CODE, "1A"))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("기관코드가 null이면 예외가 발생한다")
	void throwExceptionWhenInstitutionCodeIsNull() throws Exception {
		assertThatThrownBy(() -> invokeValidateInstitutionCode(null))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID.getCode());
	}

	@Test
	@DisplayName("기관코드가 숫자 3자리가 아니면 예외가 발생한다")
	void throwExceptionWhenInstitutionCodeIsInvalid() throws Exception {
		assertThatThrownBy(() -> invokeValidateInstitutionCode("26A"))
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID.getCode());
	}

	/**
	 * generate()에서는 InstitutionCode enum의 bankCode가 항상 숫자 3자리이므로
	 * validateInstitutionCode의 예외 분기에 도달할 수 없어 리플렉션으로 직접 호출한다.
	 */
	private static void invokeValidateInstitutionCode(final String institutionCode) throws Throwable {
		final Method method =
			VirtualAccountNumberGenerator.class.getDeclaredMethod("validateInstitutionCode", String.class);
		method.setAccessible(true);
		try {
			method.invoke(null, institutionCode);
		} catch (final InvocationTargetException exception) {
			throw exception.getCause();
		}
	}
}