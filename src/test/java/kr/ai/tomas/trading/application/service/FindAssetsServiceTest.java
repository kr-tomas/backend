package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.out.BrokerAssetPort;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FindAssetsServiceTest {
	@InjectMocks
	private FindHoldingsService findHoldingsService;

	@Mock
	private BrokerAssetPort brokerAssetPort;

	/**
	 * 보유 주식 조회를 외부 포트에 위임하고 결과를 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("보유 주식 조회 결과를 반환한다")
	void 보유_주식_조회_결과를_반환한다() {
		/* given */
		FindHoldingAssetsCommand command = new FindHoldingAssetsCommand(Broker.TOSS, 1, null);
		HoldingAssetsResult expected = mock(HoldingAssetsResult.class);
		when(expected.items()).thenReturn(List.of());
		when(brokerAssetPort.findHoldingAssets(command)).thenReturn(expected);
		log.info("보유 주식 조회 서비스를 테스트합니다. broker={}, symbolFilterPresent={}",
			command.broker(), command.symbol() != null);

		/* when */
		HoldingAssetsResult actual = findHoldingsService.findHoldings(command);
		log.info("보유 주식 조회 서비스 결과입니다. holdingCount={}", actual.items().size());

		/* then */
		assertThat(actual).isEqualTo(expected);
		verify(brokerAssetPort).findHoldingAssets(command);
	}
}
