package kr.ai.tomas.securitiesoauth.service;

import static kr.ai.tomas.common.SecuritiesCompany.*;

import org.springframework.stereotype.Service;

import kr.ai.tomas.securitiesoauth.dto.KiwoomTokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenIssueResponse;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeRequest;
import kr.ai.tomas.securitiesoauth.dto.TokenRevokeResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class KiwoomOauthService implements SecuritiesOauthService {

	@Override
	public String getServiceName() {
		return KIWOOM.getEnName();
	}

	@Override
	public TokenIssueResponse issue(TokenIssueRequest tokenIssueRequest) {
		if (tokenIssueRequest instanceof KiwoomTokenIssueRequest request) {

		}
		throw new ClassCastException();
	}

	@Override
	public TokenRevokeResponse revoke(TokenRevokeRequest request) {
		return null;
	}
}