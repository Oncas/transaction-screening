package com.example.screening.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.screening.transaction.Transaction;
import com.example.screening.transaction.TransactionRepository;

import org.junit.jupiter.api.Test;

class NewCountryRuleTest {

	private static final Transaction FROM_GERMANY =
			new Transaction("ACC-1", new BigDecimal("25.00"), "EUR", "DE", Instant.parse("2026-11-27T10:00:00Z"));

	private final TransactionRepository repository = mock(TransactionRepository.class);

	private final NewCountryRule rule = new NewCountryRule(repository);

	@Test
	void flagsACountryTheAccountHasNotUsedBefore() {
		given(repository.existsByAccountId("ACC-1")).willReturn(true);
		given(repository.existsByAccountIdAndCountry("ACC-1", "DE")).willReturn(false);

		assertThat(rule.check(FROM_GERMANY))
			.hasValueSatisfying(hit -> assertThat(hit.rule()).isEqualTo("NEW_COUNTRY"));
	}

	@Test
	void doesNotFlagACountryTheAccountHasUsedBefore() {
		given(repository.existsByAccountId("ACC-1")).willReturn(true);
		given(repository.existsByAccountIdAndCountry("ACC-1", "DE")).willReturn(true);

		assertThat(rule.check(FROM_GERMANY)).isEmpty();
	}

	@Test
	void doesNotFlagTheFirstTransactionOfAnAccount() {
		// With no history, every country is new; flagging it would open a
		// case for every new customer.
		given(repository.existsByAccountId("ACC-1")).willReturn(false);

		assertThat(rule.check(FROM_GERMANY)).isEmpty();
	}

}
