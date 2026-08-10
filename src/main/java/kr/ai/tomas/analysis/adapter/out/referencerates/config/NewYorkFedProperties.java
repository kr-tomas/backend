package kr.ai.tomas.analysis.adapter.out.referencerates.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class NewYorkFedProperties {
	@Value("${new-york-fed.base-url:https://markets.newyorkfed.org}")
	private String baseUrl;

	@Value("${new-york-fed.path.latest-reference-rates:/api/rates/all/latest.json}")
	private String latestReferenceRatesPath;
}
