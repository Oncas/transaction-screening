package com.example.screening.fraudcase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.transaction.Transaction;

import org.junit.jupiter.api.Test;

class FraudCaseTest {

	private final FraudCase fraudCase = new FraudCase(
			new Transaction("ACC-1", new BigDecimal("20000.00"), "EUR", "LT", Instant.parse("2026-11-27T10:00:00Z")),
			List.of(new RuleHit("LARGE_AMOUNT", "too large")));

	@Test
	void aNewCaseIsOpen() {
		assertThat(fraudCase.getStatus()).isEqualTo(CaseStatus.OPEN);
	}

	@Test
	void movesThroughTheWholeFlow() {
		fraudCase.moveTo(CaseStatus.IN_REVIEW);
		fraudCase.moveTo(CaseStatus.CLOSED);

		assertThat(fraudCase.getStatus()).isEqualTo(CaseStatus.CLOSED);
	}

	@Test
	void rejectsSkippingTheReviewAndKeepsItsStatus() {
		assertThatThrownBy(() -> fraudCase.moveTo(CaseStatus.CLOSED))
			.isInstanceOf(InvalidStatusChangeException.class)
			.hasMessage("A case cannot move from OPEN to CLOSED");

		assertThat(fraudCase.getStatus()).isEqualTo(CaseStatus.OPEN);
	}

}
