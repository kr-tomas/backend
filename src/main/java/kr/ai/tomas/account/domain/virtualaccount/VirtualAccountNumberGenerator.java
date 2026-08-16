package kr.ai.tomas.account.domain.virtualaccount;

import java.util.concurrent.ThreadLocalRandom;

import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.account.domain.type.InstitutionCode;
import lombok.experimental.UtilityClass;

/**
 * 가상계좌번호를 생성하고 검증합니다.
 *
 * <p>형식: OOO-SS-XXXXXXXX-V</p>
 *
 * <pre>
 * OOO      : 기관코드 (숫자 3자리)
 * SS       : 과목코드 (숫자 2자리)
 * XXXXXXXX : 숫자 및 영문 대문자로 구성된 랜덤 일련번호
 * V        : 검증번호 (숫자 1자리)
 * </pre>
 *
 * <p>일련번호에서 숫자와 혼동하기 쉬운 다음 영문자는 제외합니다.</p>
 *
 * <pre>
 * B, G, I, L, O, Q, S, Z
 * </pre>
 *
 * <p>숫자 0~9는 모두 사용할 수 있습니다.</p>
 */
@UtilityClass
public final class VirtualAccountNumberGenerator {
	private static final int SERIAL_LENGTH = 8;
	/**
	 * 숫자 0~9 +
	 * 숫자와 혼동하기 쉬운 문자를 제외한 영문 대문자.
	 */
	private static final String SERIAL_CHARACTERS = "0123456789ACDEFHJKMNPRTUVWXY";

	/**
	 * 가상계좌번호를 생성합니다.
	 *
	 * @param institutionCode 기관코드 (숫자 3자리)
	 * @param subjectCode 과목코드 (숫자 2자리)
	 * @return 생성된 가상계좌번호
	 */
	public static String generate(final InstitutionCode institutionCode, final String subjectCode) {
		validateInstitutionCode(institutionCode.getBankCode());
		validateSubjectCode(subjectCode);

		final String serialNumber = generateSerialNumber();
		int verificationDigit = VirtualAccountNumberValidator.calculateVerificationDigit(subjectCode, serialNumber);

		return "%s-%s-%s-%d".formatted(
			institutionCode.getBankCode(),
			subjectCode,
			serialNumber,
			verificationDigit
		);
	}

	/**
	 * 숫자와 허용된 영문 대문자로 구성된
	 * 8자리 랜덤 일련번호를 생성합니다.
	 */
	private static String generateSerialNumber() {
		final ThreadLocalRandom random = ThreadLocalRandom.current();

		final char[] serialNumber = new char[SERIAL_LENGTH];

		for (int index = 0; index < SERIAL_LENGTH; index++) {
			final int randomIndex = random.nextInt(SERIAL_CHARACTERS.length());
			serialNumber[index] = SERIAL_CHARACTERS.charAt(randomIndex);
		}

		return new String(serialNumber);
	}

	private static void validateInstitutionCode(final String institutionCode) {
		if (institutionCode == null || !institutionCode.matches("\\d{3}")) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_INSTITUTION_CODE_INVALID);
		}
	}

	private static void validateSubjectCode(final String subjectCode) {
		if (subjectCode == null || !subjectCode.matches("\\d{2}")) {
			throw new AccountException(AccountErrorCode.VIRTUAL_ACCOUNT_SUBJECT_CODE_INVALID);
		}
	}
}