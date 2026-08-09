package kr.ai.tomas.analysis.adapter.out.fearandgreedindex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class CnnProperties {
	@Value("${cnn.baseUrl:https://production.dataviz.cnn.io}")
	private String baseUrl;

	@Value("${cnn.path.fearAndGreedIndex:/index/fearandgreed/graphdata}")
	private String fearAndGreedIndexPath;
}
