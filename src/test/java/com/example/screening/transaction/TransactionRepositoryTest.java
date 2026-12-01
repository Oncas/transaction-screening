package com.example.screening.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class TransactionRepositoryTest {

	private static final String ACCOUNT = "ACC-1";

	private static final String OTHER_ACCOUNT = "ACC-2";

	private static final Instant WINDOW_START = Instant.parse("2026-11-27T10:00:00Z");

	private static final Instant WINDOW_END = Instant.parse("2026-11-27T10:10:00Z");

	private static final Instant INSIDE_WINDOW = WINDOW_START.plus(Duration.ofMinutes(5));

	@Autowired
	TransactionRepository repository;

	@Test
	void countsTheAccountsTransactionsInsideTheWindowIncludingItsEdges() {
		save(ACCOUNT, "LT", WINDOW_START.minusSeconds(1));
		save(ACCOUNT, "LT", WINDOW_START);
		save(ACCOUNT, "LT", INSIDE_WINDOW);
		save(ACCOUNT, "LT", WINDOW_END);
		save(ACCOUNT, "LT", WINDOW_END.plusSeconds(1));
		save(OTHER_ACCOUNT, "LT", INSIDE_WINDOW);

		assertThat(repository.countByAccountIdAndOccurredAtBetween(ACCOUNT, WINDOW_START, WINDOW_END)).isEqualTo(3);
	}

	@Test
	void findsWhetherTheAccountHasUsedACountry() {
		save(ACCOUNT, "LT", WINDOW_START);
		save(OTHER_ACCOUNT, "DE", WINDOW_START);

		assertThat(repository.existsByAccountId(ACCOUNT)).isTrue();
		assertThat(repository.existsByAccountId("ACC-UNKNOWN")).isFalse();
		assertThat(repository.existsByAccountIdAndCountry(ACCOUNT, "LT")).isTrue();
		assertThat(repository.existsByAccountIdAndCountry(ACCOUNT, "DE")).isFalse();
	}

	private void save(String accountId, String country, Instant occurredAt) {
		repository.save(new Transaction(accountId, new BigDecimal("10.00"), "EUR", country, occurredAt));
	}

}
