package kr.ai.tomas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class TomasApplication {
	public static void main(String[] args) {
		SpringApplication.run(TomasApplication.class, args);
	}
}