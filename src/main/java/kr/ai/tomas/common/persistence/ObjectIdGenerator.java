package kr.ai.tomas.common.persistence;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/** UUID 대용으로 쓰는 {@link ObjectId}를 생성하는 컴포넌트입니다. */
@Component
@RequiredArgsConstructor
public class ObjectIdGenerator {

	private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private static final String TIMESTAMP_SALT = "OBJECT_ID_V1";
	private static final long FNV_OFFSET_BASIS = 0xcbf29ce484222325L;
	private static final long FNV_PRIME = 0x100000001b3L;
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
	private static final int RANDOM_LENGTH = 11;
	private static final int TIME_LENGTH = 14;
	private static final String CODE_PATTERN = "[0-9A-Za-z]{4}";

	private final Clock clock;

	/**
	 * 서비스 코드, 카테고리 코드, 타임스탬프 노출 여부로 신규 {@link ObjectId}를 생성합니다.
	 *
	 * @param serviceCode 영문/숫자 4자리 서비스 코드
	 * @param categoryCode 영문/숫자 4자리 카테고리 코드
	 * @param timestampMode 타임스탬프를 그대로 노출할지 해시로 감출지 여부
	 * @return 생성된 ObjectId
	 */
	public ObjectId generate(
		final String serviceCode,
		final String categoryCode,
		final TimestampMode timestampMode
	) {
		validate(serviceCode, categoryCode);

		return generateWithoutValidation(serviceCode, categoryCode, timestampMode);
	}

	/**
	 * {@link ObjectIdCode}와 타임스탬프 노출 여부로 신규 {@link ObjectId}를 생성합니다.
	 *
	 * @param code 모듈별로 정의된 서비스 코드/카테고리 코드
	 * @param timestampMode 타임스탬프를 그대로 노출할지 해시로 감출지 여부
	 * @return 생성된 ObjectId
	 */
	public ObjectId generate(final ObjectIdCode code, final TimestampMode timestampMode) {
		return generate(code.getServiceCode(), code.getCategoryCode(), timestampMode);
	}

	private ObjectId generateWithoutValidation(
		final String serviceCode,
		final String categoryCode,
		final TimestampMode timestampMode
	) {
		final String timestamp = LocalDateTime.now(clock).format(TIMESTAMP_FORMATTER);

		final String timePart = switch (timestampMode) {
			case VISIBLE -> timestamp;
			case HIDDEN -> maskTimestamp(serviceCode, categoryCode, timestamp);
		};

		final String randomPart = generateRandomBase62(RANDOM_LENGTH);

		return ObjectId.of("%s-%s-%s-%s".formatted(serviceCode, categoryCode, timePart, randomPart));
	}

	private String maskTimestamp(
		final String serviceCode,
		final String categoryCode,
		final String timestamp
	) {
		final String source = String.join(":", TIMESTAMP_SALT, serviceCode, categoryCode, timestamp);
		final long hash = fnv1a64(source);

		return toBase62(BigInteger.valueOf(hash).toByteArray(), TIME_LENGTH);
	}

	/** FNV-1a 64bit 해시. 암호학적 안전성이 아니라 타임스탬프를 감추는 용도입니다. */
	private long fnv1a64(final String source) {
		long hash = FNV_OFFSET_BASIS;

		for (final byte b : source.getBytes(StandardCharsets.UTF_8)) {
			hash ^= (b & 0xff);
			hash *= FNV_PRIME;
		}

		return hash;
	}

	private String generateRandomBase62(final int length) {
		final StringBuilder result = new StringBuilder(length);

		for (int i = 0; i < length; i++) {
			result.append(BASE62.charAt(RANDOM.nextInt(BASE62.length())));
		}

		return result.toString();
	}

	private String toBase62(final byte[] bytes, final int length) {
		final BigInteger base = BigInteger.valueOf(BASE62.length());
		BigInteger value = new BigInteger(1, bytes).mod(base.pow(length));

		final StringBuilder result = new StringBuilder(length);

		for (int i = 0; i < length; i++) {
			final BigInteger[] divRem = value.divideAndRemainder(base);
			result.append(BASE62.charAt(divRem[1].intValue()));
			value = divRem[0];
		}

		return result.reverse().toString();
	}

	private void validate(final String serviceCode, final String categoryCode) {
		if (serviceCode == null || !serviceCode.matches(CODE_PATTERN)) {
			throw new IllegalArgumentException("serviceCode는 영문/숫자 4자리여야 합니다.");
		}

		if (categoryCode == null || !categoryCode.matches(CODE_PATTERN)) {
			throw new IllegalArgumentException("categoryCode는 영문/숫자 4자리여야 합니다.");
		}
	}
}
