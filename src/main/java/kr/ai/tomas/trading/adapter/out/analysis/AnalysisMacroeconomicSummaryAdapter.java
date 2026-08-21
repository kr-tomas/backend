package kr.ai.tomas.trading.adapter.out.analysis;

import java.util.stream.Collectors;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.DefaultReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.EFFRReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.ReferenceRateResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult.SOFRAIReferenceRateResult;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.port.out.MacroeconomicSummaryPort;
import lombok.RequiredArgsConstructor;

/** 공포·탐욕 지수와 미국 기준금리를 매매 판단 근거 문장으로 요약하는 어댑터입니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.OUT)
public class AnalysisMacroeconomicSummaryAdapter implements MacroeconomicSummaryPort {
	private final FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase;
	private final FindReferenceRatesUseCase findReferenceRatesUseCase;

	@Override
	public String summarize() {
		final FearAndGreedIndexResult index = findFearAndGreedIndexUseCase.findFearAndGreedIndex();
		return "공포탐욕지수 %s(%s), 미국 기준금리 %s".formatted(index.score(), index.sentiment(), summarizeRates());
	}

	/** 조회된 기준금리를 타입별로 한 줄에 이어 붙입니다. */
	private String summarizeRates() {
		return findReferenceRatesUseCase.findReferenceRates().rates().stream()
			.map(this::describe)
			.collect(Collectors.joining(", "));
	}

	/** 기준금리 한 건을 타입에 맞는 표기로 변환합니다. */
	private String describe(final ReferenceRateResult rate) {
		return switch (rate) {
			case DefaultReferenceRateResult defaultRate ->
				"%s %s%%".formatted(defaultRate.type(), defaultRate.percentRate());
			case EFFRReferenceRateResult effr -> "%s %s%%".formatted(effr.type(), effr.percentRate());
			case SOFRAIReferenceRateResult sofrai -> "%s 지수 %s".formatted(sofrai.type(), sofrai.index());
		};
	}
}
