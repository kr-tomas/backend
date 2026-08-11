package kr.ai.tomas.common.retry;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RetryAttemptContextTest {
	@Test
	void 최초_호출과_중첩된_재시도_번호를_제공한다() {
		assertThat(RetryAttemptContext.current()).isZero();

		RetryAttemptContext.push(1);
		RetryAttemptContext.push(2);
		assertThat(RetryAttemptContext.current()).isEqualTo(2);
		RetryAttemptContext.pop();
		assertThat(RetryAttemptContext.current()).isEqualTo(1);
		RetryAttemptContext.pop();

		assertThat(RetryAttemptContext.current()).isZero();
	}
}
