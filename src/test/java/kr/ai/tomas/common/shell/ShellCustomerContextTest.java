package kr.ai.tomas.common.shell;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.persistence.ObjectId;

class ShellCustomerContextTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260824000000-aaaaaaaaaaa");

	@Test
	void 선택한_고객을_다음_명령에서도_유지한다() {
		final ShellCustomerContext context = new ShellCustomerContext();

		context.use(CUSTOMER_ID, "토마스");

		assertThat(context.customerId()).isEqualTo(CUSTOMER_ID);
		assertThat(context.nickname()).isEqualTo("토마스");
	}

	@Test
	void 선택한_고객이_없으면_선택_명령을_안내한다() {
		assertThatThrownBy(new ShellCustomerContext()::customerId)
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("customer use");
		assertThat(new ShellCustomerContext().nickname()).isEqualTo("미선택");
	}
}
