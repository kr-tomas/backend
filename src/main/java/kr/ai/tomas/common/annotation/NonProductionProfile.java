package kr.ai.tomas.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Profile;

/** 운영 환경에서 제공하지 않는 Spring Bean을 허용된 비운영 프로필에서만 활성화합니다. */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Profile({"local", "dev"})
public @interface NonProductionProfile {
}
