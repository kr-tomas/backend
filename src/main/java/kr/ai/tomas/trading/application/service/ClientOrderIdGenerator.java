package kr.ai.tomas.trading.application.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

/** 증권사 코드, 시각, 노드, 시퀀스와 난수로 36자 주문 ID를 생성합니다. */
@Component
public class ClientOrderIdGenerator {
	private static final int PREFIX_LENGTH = 4;
	private static final int NODE_COUNT = 36 * 36;
	private static final int SEQUENCE_COUNT = 36 * 36 * 36 * 36;
	private static final long RANDOM_COUNT = 101_559_956_668_416L;
	private static final char[] BASE36 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	private final Clock clock;
	private final SecureRandom random;
	private final AtomicLong sequence;
	private final String nodeId;

	/** 주문 ID 생성에 사용할 시계와 노드 ID를 설정합니다. */
	public ClientOrderIdGenerator(
		final Clock clock,
		@Value("${app.node-id:}") final String configuredNodeId
	) {
		this.clock = clock;
		this.random = new SecureRandom();
		this.sequence = new AtomicLong(random.nextInt(SEQUENCE_COUNT));
		this.nodeId = encode(resolveNodeId(configuredNodeId), 2);
	}

	/** 증권사 코드가 접두어인 36자 주문 ID를 생성합니다. */
	public ClientOrderId generate(final Broker broker) {
		if (broker == null || broker.code().length() != PREFIX_LENGTH) {
			throw new TradingException(TradingErrorCode.CLIENT_ORDER_ID_INVALID);
		}
		final Instant now = clock.instant();
		final String timestamp = TIME_FORMAT.format(LocalDateTime.ofInstant(now, clock.getZone()));
		final String milliseconds = "%03d".formatted(now.getNano() / 1_000_000);
		final String sequenceValue = encode(Math.floorMod(sequence.getAndIncrement(), SEQUENCE_COUNT), 4);
		final String randomValue = encode(random.nextLong(RANDOM_COUNT), 9);
		return new ClientOrderId(broker.code() + timestamp + milliseconds + nodeId + sequenceValue + randomValue);
	}

	/** 설정값 또는 실행 환경의 호스트 식별자로 노드 번호를 결정합니다. */
	private int resolveNodeId(final String configuredNodeId) {
		if (StringUtils.hasText(configuredNodeId)) {
			return Math.floorMod(Integer.parseInt(configuredNodeId), NODE_COUNT);
		}
		return Math.floorMod(System.getenv().getOrDefault("HOSTNAME", "localhost").hashCode(), NODE_COUNT);
	}

	/** 양수를 지정한 길이의 Base36 대문자 문자열로 변환합니다. */
	private static String encode(long value, final int length) {
		final char[] encoded = new char[length];
		for (int index = length - 1; index >= 0; index--) {
			encoded[index] = BASE36[(int)(value % BASE36.length)];
			value /= BASE36.length;
		}
		return new String(encoded);
	}
}
