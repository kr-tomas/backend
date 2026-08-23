package kr.ai.tomas.analysis.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellOutput;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class AnalysisShell {
	private final FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase;
	private final FindReferenceRatesUseCase findReferenceRatesUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "analysis fear-greed", description = "현재 공포·탐욕 지수를 조회합니다.")
	public String findFearAndGreedIndex() {
		return shellOutput.print(findFearAndGreedIndexUseCase.findFearAndGreedIndex());
	}

	@Command(name = "analysis reference-rates", description = "최신 미국 기준금리를 조회합니다.")
	public String findReferenceRates() {
		return shellOutput.print(findReferenceRatesUseCase.findReferenceRates());
	}
}
