package kr.ai.tomas.reporting.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;
import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.ConvertMarkdownToPdfUseCase;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.port.in.CreateMarkdownDocumentUseCase;
import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.port.in.RequestReportEmailUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class ReportingShell {
	private final CreateMacroeconomicReportUseCase createMacroeconomicReportUseCase;
	private final CreatePortfolioReportUseCase createPortfolioReportUseCase;
	private final CreateMarkdownDocumentUseCase createMarkdownDocumentUseCase;
	private final ConvertMarkdownToPdfUseCase convertMarkdownToPdfUseCase;
	private final RequestReportEmailUseCase requestReportEmailUseCase;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "report macroeconomic", description = "거시경제 리포트 생성을 요청합니다.")
	public String createMacroeconomicReport() {
		return shellOutput.print(createMacroeconomicReportUseCase.createMacroeconomicReport());
	}

	@Command(name = "report portfolio", description = "포트폴리오 리포트 생성을 요청합니다.")
	public String createPortfolioReport() {
		final String broker = shellInput.select("증권사", "TOSS");
		final int accountSequence = Integer.parseInt(shellInput.required("계좌 순번"));
		return shellOutput.print(createPortfolioReportUseCase.createPortfolioReport(broker, accountSequence));
	}

	@Command(name = "report markdown", description = "Markdown 문서를 생성합니다.")
	public String createMarkdownDocument() {
		return shellOutput.print(createMarkdownDocumentUseCase.createMarkdownDocument(
			new CreateMarkdownDocumentCommand(shellInput.required("파일명"), shellInput.required("Markdown 내용"))));
	}

	@Command(name = "report pdf", description = "저장된 Markdown 문서를 PDF로 변환합니다.")
	public String convertMarkdownToPdf() {
		return shellOutput.print(convertMarkdownToPdfUseCase.convertMarkdownToPdf(
			new ConvertMarkdownToPdfCommand(shellInput.required("Markdown 파일명"))));
	}

	@Command(name = "report email", description = "생성된 리포트의 이메일 발송을 요청합니다.")
	public String requestReportEmail() {
		return shellOutput.print(requestReportEmailUseCase.requestReportEmail(
			new SendReportEmailCommand(shellInput.required("리포트 ID"), shellInput.required("수신 이메일"))));
	}
}
