package kr.ai.tomas;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
class TomasApplicationTests {

	@Test
	void contextLoads() {
		log.info("Spring application context loaded successfully. application={}", TomasApplication.class.getSimpleName());
	}

	@Test
	void verifyModularity() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		log.info("Verifying application modules. modules={}", modules);
		modules.verify();
		log.info("Application module verification completed successfully.");
	}

	@Test
	void createDocumentation() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		log.info("Generating Spring Modulith documentation. outputFolder={}", "docs/spring-modulith");
		Assertions.assertThatCode(() ->
			new Documenter(
				modules,
				Documenter.Options.defaults()
					.withOutputFolder("docs/spring-modulith")
			).writeDocumentation()).doesNotThrowAnyException();
		log.info("Spring Modulith documentation generation completed.");
	}
}
