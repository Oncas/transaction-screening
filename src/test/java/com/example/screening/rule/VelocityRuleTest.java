package com.example.screening.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.screening.transaction.Transaction;
import com.example.screening.transaction.TransactionRepository;

import org.junit.jupiter.api.Test;

class VelocityRuleTest {

	private static final Instant NOW = Instant.parse("2026-11-27T10:10:00Z");

	private static final Instant TEN_MINUTES_EARLIER = Instant.parse("2026-11-27T10:00:00Z");

	private static final Transaction TRANSACTION =
			new Transaction("ACC-1", new BigDecimal("25.00"), "EUR", "LT", NOW);

	private final TransactionRepository repository = mock(TransactionRepository.class);

	private final VelocityRule rule = new VelocityRule(repository);

	@Test
	void flagsTheSixthTransactionWithinTenMinutes() {
		earlierTransactionsInWindow(5);

		assertThat(rule.check(TRANSACTION))
			.hasValueSatisfying(hit -> assertThat(hit.rule()).isEqualTo("VELOCITY"));
	}

	@Test
	void doesNotFlagTheFifthTransactionWithinTenMinutes() {
		earlierTransactionsInWindow(4);

		assertThat(rule.check(TRANSACTION)).isEmpty();
	}

	// The mock only answers for exactly this account and window; any other
	// arguments get 0, so a wrong window makes the flagging test fail.
	private void earlierTransactionsInWindow(long count) {
		given(repository.countByAccountIdAndOccurredAtBetween("ACC-1", TEN_MINUTES_EARLIER, NOW)).willReturn(count);
	}

}
