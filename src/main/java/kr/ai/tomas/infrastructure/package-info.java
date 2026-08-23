@org.springframework.modulith.ApplicationModule(
	allowedDependencies = {"account::api", "common", "customer::api"},
	displayName = "Infrastructure(인프라)"
)
package kr.ai.tomas.infrastructure;