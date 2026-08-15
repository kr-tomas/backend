package kr.ai.tomas.reporting.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 거시경제 리포트 정기 생성과 이메일 발송 설정입니다.
 *
 * @param recipients 리포트를 받을 이메일 주소 목록
 */
@ConfigurationProperties(prefix = "reporting.macroeconomic.schedule")
public record MacroeconomicReportScheduleProperties(List<String> recipients) {
	public MacroeconomicReportScheduleProperties {
		recipients = recipients == null ? List.of() : recipients.stream()
			.filter(recipient -> recipient != null && !recipient.isBlank())
			.map(String::trim)
			.toList();
	}
}
