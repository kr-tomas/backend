package kr.ai.tomas.reporting.adapter.in.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;

public record CreateMarkdownDocumentRequest(
	@NotBlank
	@Size(max = 200)
	@Pattern(regexp = "[\\p{L}\\p{N}._ -]+\\.md")
	String fileName,
	@NotBlank
	@Size(max = 1_000_000)
	String content
) {
	/**
	 * API 요청을 Markdown 문서 생성 명령으로 변환합니다.
	 *
	 * @return Markdown 문서 생성 명령
	 */
	public CreateMarkdownDocumentCommand toCommand() {
		return new CreateMarkdownDocumentCommand(fileName, content);
	}
}
