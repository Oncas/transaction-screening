package com.example.screening.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

// Starts only JPA and an in-memory database; each test is rolled back.
@DataJpaTest
class TransactionRepositoryTest {

	private static final Instant FROM = Instant.parse("2026-11-27T10:00:00Z");

	private static final Instant TO = Instant.parse("2026-11-27T10:10:00Z");

	@Autowired
	TransactionRepository repository;

	@Test
	void countsTheAccountsTransactionsInsideTheWindowIncludingItsEdges() {
		save("ACC-1", "LT", "2026-11-27T09:59:59Z"); // just before
		save("ACC-1", "LT", "2026-11-27T10:00:00Z"); // start
		save("ACC-1", "LT", "2026-11-27T10:05:00Z");
		save("ACC-1", "LT", "2026-11-27T10:10:00Z"); // end
		save("ACC-1", "LT", "2026-11-27T10:10:01Z"); // just after
		save("ACC-2", "LT", "2026-11-27T10:05:00Z"); // other account

		assertThat(repository.countByAccountIdAndOccurredAtBetween("ACC-1", FROM, TO)).isEqualTo(3);
	}

	@Test
	void findsWhetherTheAccountHasUsedACountry() {
		save("ACC-1", "LT", "2026-11-27T10:00:00Z");
		save("ACC-2", "DE", "2026-11-27T10:00:00Z");

		assertThat(repository.existsByAccountId("ACC-1")).isTrue();
		assertThat(repository.existsByAccountId("ACC-3")).isFalse();
		assertThat(repository.existsByAccountIdAndCountry("ACC-1", "LT")).isTrue();
		assertThat(repository.existsByAccountIdAndCountry("ACC-1", "DE")).isFalse();
	}

	private void save(String accountId, String country, String occurredAt) {
		repository.save(new Transaction(accountId, new BigDecimal("10.00"), "EUR", country, Instant.parse(occurredAt)));
	}

}
