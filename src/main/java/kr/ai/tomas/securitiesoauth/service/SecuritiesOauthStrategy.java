package kr.ai.tomas.securitiesoauth.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import kr.ai.tomas.common.annotation.StrategyComponent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@StrategyComponent
public class SecuritiesOauthStrategy {
	private final Map<String, SecuritiesOauthService> securitiesOAuthStrategy = new HashMap<>();

	public SecuritiesOauthStrategy(List<SecuritiesOauthService> services) {
		for (SecuritiesOauthService service : services) {
			String securitiesName = service.getServiceName().toUpperCase();
			securitiesOAuthStrategy.put(securitiesName, service);

			log.info("등록된 증권사 [{}]", securitiesName);
		}
	}

	public SecuritiesOauthService getService(String securitiesName) {
		String securitiesUpperName = securitiesName.toUpperCase();
		Optional<SecuritiesOauthService> service = Optional.ofNullable(
			securitiesOAuthStrategy.get(securitiesUpperName));
		return service.orElseThrow(
			() -> new IllegalArgumentException("지원하지 않는 증권사입니다. [" + securitiesUpperName + "]"));
	}
}