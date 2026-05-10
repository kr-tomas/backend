package kr.ai.tomas.securitiesoauth.dto;

import java.time.LocalDateTime;

public record TokenIssueResponse(
	String securities,
	LocalDateTime issueTime,
	LocalDateTime expiresTime
) {
}