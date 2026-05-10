package kr.ai.tomas.securitiesoauth.service;

import kr.ai.tomas.common.pattern.StrategyPattern;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueResponse;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeResponse;

public interface SecuritiesOauthService extends StrategyPattern {
	TokenIssueResponse issue(TokenIssueRequest request);

	TokenRevokeResponse revoke(TokenRevokeRequest request);
}