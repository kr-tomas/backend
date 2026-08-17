package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ObjectIdConverterTest {
	private static final String VALUE = "rept-acct-20260810030000-abc1234defg";
	private static final ObjectId OBJECT_ID = ObjectId.of(VALUE);
	private final ObjectIdConverter converter = new ObjectIdConverter();

	@Test
	void ObjectId를_문자열로_변환한다() {
		assertThat(converter.convertToDatabaseColumn(OBJECT_ID)).isEqualTo(VALUE);
	}

	@Test
	void 문자열을_ObjectId로_복원한다() {
		assertThat(converter.convertToEntityAttribute(VALUE)).isEqualTo(OBJECT_ID);
	}

	@Test
	void null은_변환하지_않는다() {
		assertThat(converter.convertToDatabaseColumn(null)).isNull();
		assertThat(converter.convertToEntityAttribute(null)).isNull();
	}
}
