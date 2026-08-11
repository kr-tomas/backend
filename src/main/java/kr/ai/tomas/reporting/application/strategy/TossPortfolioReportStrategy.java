package kr.ai.tomas.reporting.application.strategy;

import org.springframework.stereotype.Component;

import kr.ai.tomas.reporting.markdown.MarkdownImage;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageAlignment;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageLength;
import kr.ai.tomas.reporting.markdown.MarkdownImage.ImageMargin;

/** 토스증권 브랜딩을 적용하는 포트폴리오 리포트 전략입니다. */
@Component
public class TossPortfolioReportStrategy extends AbstractPortfolioReportStrategy {
	public static final String IMAGE_PATH = "logo-kr-toss-securities.png";

	@Override
	public String brokerCode() {
		return "TOSS";
	}

	@Override
	protected String brokerName() {
		return "토스증권";
	}

	@Override
	protected MarkdownImage brokerLogo() {
		return MarkdownImage.of(brokerName(), IMAGE_PATH)
			.height(ImageLength.pixels(40))
			.margin(ImageMargin.verticalHorizontal(ImageLength.pixels(8), ImageLength.zero()))
			.alignment(ImageAlignment.LEFT);
	}

	@Override
	protected String referenceText() {
		return "본 문서는 토스증권 계좌 조회 데이터를 기반으로 자동 생성되었습니다. "
			+ "시세 및 평가 금액은 조회 시점에 따라 달라질 수 있으며 투자 판단의 단독 근거로 사용하지 마세요.";
	}
}
