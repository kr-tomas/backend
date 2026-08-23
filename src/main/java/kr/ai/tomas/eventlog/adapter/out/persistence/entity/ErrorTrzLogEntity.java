package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.EncryptedStringConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "error_trz_log", schema = "EVLG")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ErrorTrzLogEntity {
	@EmbeddedId
	private TrzMethodLogId id;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumns({
		@JoinColumn(name = "trz_event_id", referencedColumnName = "trz_event_id", nullable = false,
			columnDefinition = "CHAR(36)"),
		@JoinColumn(name = "trz_tr_dt", referencedColumnName = "trz_tr_dt", nullable = false,
			columnDefinition = "CHAR(8)"),
		@JoinColumn(name = "trz_tr_tm", referencedColumnName = "trz_tr_tm", nullable = false,
			columnDefinition = "CHAR(8)"),
		@JoinColumn(name = "sequence_number", referencedColumnName = "sequence_number", nullable = false,
			columnDefinition = "CHAR(2)"),
		@JoinColumn(name = "method_sequence_number", referencedColumnName = "method_sequence_number", nullable = false,
			columnDefinition = "CHAR(2)")
	})
	private TrzMethodLogEntity method;

	@Column(name = "error_code", nullable = false, columnDefinition = "CHAR(9)")
	private String errorCode;

	@Column(name = "exception_type", nullable = false, length = 255)
	private String exceptionType;

	@Convert(converter = EncryptedStringConverter.class)
	@Column(name = "error_message", columnDefinition = "TEXT")
	private String errorMessage;

	@Convert(converter = EncryptedStringConverter.class)
	@Column(name = "stack_trace", nullable = false, columnDefinition = "TEXT")
	private String stackTrace;

	@Builder
	public ErrorTrzLogEntity(
		final String errorCode,
		final String exceptionType,
		final String errorMessage,
		final String stackTrace
	) {
		this.errorCode = errorCode;
		this.exceptionType = exceptionType;
		this.errorMessage = errorMessage;
		this.stackTrace = stackTrace;
	}

	/** 실패한 메서드 실행을 연결합니다. */
	void attachTo(final TrzMethodLogEntity method) {
		this.method = method;
		this.id = method.getId();
	}
}
