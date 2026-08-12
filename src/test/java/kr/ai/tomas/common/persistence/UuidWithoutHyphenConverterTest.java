package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class UuidWithoutHyphenConverterTest {
	private static final Logger log = LoggerFactory.getLogger(UuidWithoutHyphenConverterTest.class);
	private static final String COMPACT_UUID = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
	private static final UUID UUID_VALUE = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
	private final UuidWithoutHyphenConverter converter = new UuidWithoutHyphenConverter();

	@Test
	void UUID를_하이픈_없는_32자리_문자열로_변환한다() {
		assertThat(converter.convertToDatabaseColumn(UUID_VALUE)).isEqualTo(COMPACT_UUID);
		log.info("UUID converted to compact database value. value={}", COMPACT_UUID);
	}

	@Test
	void 하이픈_없는_32자리_문자열을_UUID로_복원한다() {
		assertThat(converter.convertToEntityAttribute(COMPACT_UUID)).isEqualTo(UUID_VALUE);
	}

	@Test
	void null은_변환하지_않는다() {
		assertThat(converter.convertToDatabaseColumn(null)).isNull();
		assertThat(converter.convertToEntityAttribute(null)).isNull();
	}

	@Test
	void DB_UUID가_32자리가_아니면_거부한다() {
		assertThatThrownBy(() -> converter.convertToEntityAttribute("invalid"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("DB UUID는 하이픈 없는 32자리여야 합니다.");
	}
}
