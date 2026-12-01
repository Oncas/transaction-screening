package com.example.screening.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.example.screening.transaction.Transaction;

import org.junit.jupiter.api.Test;

class ScreeningServiceTest {

	private static final Transaction TRANSACTION =
			new Transaction("ACC-1", new BigDecimal("25.00"), "EUR", "LT", Instant.parse("2026-11-27T10:00:00Z"));

	// FraudRule has one method, so a lambda can stand in for a rule.
	private static final FraudRule HITS_A = transaction -> Optional.of(new RuleHit("A", "reason a"));
	private static final FraudRule HITS_B = transaction -> Optional.of(new RuleHit("B", "reason b"));
	private static final FraudRule NEVER_HITS = transaction -> Optional.empty();

	@Test
	void collectsTheHitsOfEveryRuleThatMatches() {
		ScreeningService screening = new ScreeningService(List.of(HITS_A, NEVER_HITS, HITS_B));

		assertThat(screening.screen(TRANSACTION))
			.extracting(RuleHit::rule)
			.containsExactly("A", "B");
	}

	@Test
	void returnsNoHitsWhenNoRuleMatches() {
		ScreeningService screening = new ScreeningService(List.of(NEVER_HITS));

		assertThat(screening.screen(TRANSACTION)).isEmpty();
	}

}
