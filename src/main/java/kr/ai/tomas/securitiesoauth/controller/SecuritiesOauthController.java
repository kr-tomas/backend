package kr.ai.tomas.securitiesoauth.controller;

import static org.springframework.http.HttpStatus.*;

import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.securitiesoauth.dto.TokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueResponse;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeResponse;
import kr.ai.tomas.securitiesoauth.service.SecuritiesOauthService;
import kr.ai.tomas.securitiesoauth.service.SecuritiesOauthStrategy;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SecuritiesOauthController {
	private final SecuritiesOauthStrategy securitiesOauthStrategyProcessor;

	@PostMapping("/securities/token/issue")
	public ResponseEntity<TokenIssueResponse> issue(
		@RequestParam("securities") String securities,
		@RequestBody TokenIssueRequest request
	) {
		SecuritiesOauthService service = securitiesOauthStrategyProcessor.getService(securities);
		TokenIssueResponse issue = service.issue(request);
		return ResponseEntity.status(CREATED).body(issue);
	}

	@DeleteMapping("/securites/token/revoke")
	public ResponseEntity<TokenRevokeResponse> revoke(
		@Param("securities") String securities,
		@RequestBody TokenRevokeRequest request
	) {
		SecuritiesOauthService service = securitiesOauthStrategyProcessor.getService(securities);
		TokenRevokeResponse revoke = service.revoke(request);
		return ResponseEntity.ok(revoke);
	}
}