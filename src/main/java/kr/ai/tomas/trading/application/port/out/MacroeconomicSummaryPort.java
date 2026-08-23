package kr.ai.tomas.trading.application.port.out;

/** 매매 판단 근거로 사용할 거시경제 지표를 조회합니다. */
public interface MacroeconomicSummaryPort {
	/**
	 * 현재 거시경제 지표를 한 줄 요약으로 조회합니다.
	 *
	 * @return 거시경제 지표 요약
	 */
	String summarize();
}
