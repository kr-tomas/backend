package kr.ai.tomas.securitiesoauth.service;

import static kr.ai.tomas.common.SecuritiesCompany.*;

import org.springframework.stereotype.Service;

import kr.ai.tomas.securitiesoauth.dto.KoreainvestmentTokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueResponse;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class KoreainvestmentOauthService implements SecuritiesOauthService {

	@Override
	public String getServiceName() {
		return KOREAINVESTMENT.getEnName();
	}

	@Override
	public TokenIssueResponse issue(TokenIssueRequest tokenIssueRequest) {
		if (tokenIssueRequest instanceof KoreainvestmentTokenIssueRequest request) {
			// 1. Set Securities Issus Token Request
			// 2. Send Token API
			// 3. Receive Token API
			// 3. Save OAuth2 Token
			// 4. Set Response Data
		}
		throw new ClassCastException();
	}

	@Override
	public TokenRevokeResponse revoke(TokenRevokeRequest request) {
		return null;
	}
}