package kr.ai.tomas.reporting.adapter.in.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;

public record ConvertMarkdownToPdfRequest(
	@NotBlank
	@Size(max = 200)
	@Pattern(regexp = "[\\p{L}\\p{N}._ -]+\\.md")
	String markdownFileName
) {
	/**
	 * API 요청을 PDF 변환 명령으로 변환합니다.
	 *
	 * @return PDF 변환 명령
	 */
	public ConvertMarkdownToPdfCommand toCommand() {
		return new ConvertMarkdownToPdfCommand(markdownFileName);
	}
}
