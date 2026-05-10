package kr.ai.tomas.securitiesoauth.dto;

import java.time.LocalDateTime;

public record TokenRevokeRequest(
	LocalDateTime revokeTime
) {
}