package kr.ai.tomas.notification.adapter.in.aop;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 이메일 발송 결과를 이력 DB에 저장하도록 지정합니다. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EmailDeliveryTracked {
}
