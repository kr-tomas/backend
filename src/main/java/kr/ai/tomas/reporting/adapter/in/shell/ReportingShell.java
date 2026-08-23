package kr.ai.tomas.reporting.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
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
	private final ShellOutput shellOutput;

	@Command(name = "report macroeconomic", description = "거시경제 리포트 생성을 요청합니다.")
	public String createMacroeconomicReport() {
		return shellOutput.print(createMacroeconomicReportUseCase.createMacroeconomicReport());
	}

	@Command(name = "report portfolio", description = "포트폴리오 리포트 생성을 요청합니다.")
	public String createPortfolioReport(
		@Option(longName = "broker", defaultValue = "TOSS") final String broker,
		@Option(longName = "account-sequence", required = true) final int accountSequence
	) {
		return shellOutput.print(createPortfolioReportUseCase.createPortfolioReport(broker, accountSequence));
	}

	@Command(name = "report markdown", description = "Markdown 문서를 생성합니다.")
	public String createMarkdownDocument(
		@Option(longName = "file-name", required = true) final String fileName,
		@Option(longName = "content", required = true) final String content
	) {
		return shellOutput.print(createMarkdownDocumentUseCase.createMarkdownDocument(
			new CreateMarkdownDocumentCommand(fileName, content)));
	}

	@Command(name = "report pdf", description = "저장된 Markdown 문서를 PDF로 변환합니다.")
	public String convertMarkdownToPdf(
		@Option(longName = "markdown-file-name", required = true) final String markdownFileName
	) {
		return shellOutput.print(convertMarkdownToPdfUseCase.convertMarkdownToPdf(
			new ConvertMarkdownToPdfCommand(markdownFileName)));
	}

	@Command(name = "report email", description = "생성된 리포트의 이메일 발송을 요청합니다.")
	public String requestReportEmail(
		@Option(longName = "report-id", required = true) final String reportId,
		@Option(longName = "email", required = true) final String email
	) {
		return shellOutput.print(requestReportEmailUseCase.requestReportEmail(
			new SendReportEmailCommand(reportId, email)));
	}
}
