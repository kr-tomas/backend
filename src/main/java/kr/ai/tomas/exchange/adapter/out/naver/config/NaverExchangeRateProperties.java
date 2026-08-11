package kr.ai.tomas.exchange.adapter.out.naver.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class NaverExchangeRateProperties {
	@Value("${exchange.naver.base-url:https://search.naver.com}")
	private String baseUrl;

	@Value("${exchange.naver.path:/p/csearch/content/qapirender.nhn}")
	private String path;
}
