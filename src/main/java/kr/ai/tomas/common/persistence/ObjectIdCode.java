package kr.ai.tomas.common.persistence;

/** 모듈별 {@link ObjectId} 서비스 코드/카테고리 코드를 관리하는 enum이 구현하는 인터페이스입니다. */
public interface ObjectIdCode {

	/**
	 * 서비스 코드를 반환합니다.
	 *
	 * @return 영문/숫자 4자리 서비스 코드
	 */
	String getServiceCode();

	/**
	 * 카테고리 코드를 반환합니다.
	 *
	 * @return 영문/숫자 4자리 카테고리 코드
	 */
	String getCategoryCode();
}
