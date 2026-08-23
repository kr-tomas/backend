package kr.ai.tomas.trading.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TradingActionTest {
	@Test
	void 응답에_매매_판단_단어가_있으면_해당_판단을_반환한다() {
		/* given */
		final String reply = "buy";

		/* when */
		final TradingAction action = TradingAction.from(reply);

		/* then */
		assertThat(action).isEqualTo(TradingAction.BUY);
	}

	@Test
	void 응답에_설명이_섞여_있어도_매매_판단_단어를_추출한다() {
		/* given */
		final String reply = "판단 결과는 SELL 입니다.";

		/* when */
		final TradingAction action = TradingAction.from(reply);

		/* then */
		assertThat(action).isEqualTo(TradingAction.SELL);
	}

	@Test
	void 응답에_매매_판단_단어가_없으면_보유로_처리한다() {
		/* given */
		final String reply = "잘 모르겠습니다.";

		/* when */
		final TradingAction action = TradingAction.from(reply);

		/* then */
		assertThat(action).isEqualTo(TradingAction.HOLD);
	}

	@Test
	void 응답이_비어_있으면_보유로_처리한다() {
		/* given */
		final String reply = "  ";

		/* when */
		final TradingAction action = TradingAction.from(reply);

		/* then */
		assertThat(action).isEqualTo(TradingAction.HOLD);
	}

	@Test
	void 응답이_없으면_보유로_처리한다() {
		/* given */
		final String reply = null;

		/* when */
		final TradingAction action = TradingAction.from(reply);

		/* then */
		assertThat(action).isEqualTo(TradingAction.HOLD);
	}
}
