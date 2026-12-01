package com.example.screening.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.screening.transaction.Transaction;

import org.junit.jupiter.api.Test;

class LargeAmountRuleTest {

	private final LargeAmountRule rule = new LargeAmountRule();

	@Test
	void flagsAnAmountOverTheLimit() {
		assertThat(rule.check(transactionOf("10000.01")))
			.hasValueSatisfying(hit -> assertThat(hit.rule()).isEqualTo("LARGE_AMOUNT"));
	}

	@Test
	void doesNotFlagAnAmountExactlyAtTheLimit() {
		assertThat(rule.check(transactionOf("10000.00"))).isEmpty();
	}

	@Test
	void comparesByValueNotByScale() {
		// new BigDecimal("10000").equals(new BigDecimal("10000.00")) is false,
		// because equals also compares the number of decimals.
		assertThat(rule.check(transactionOf("10000"))).isEmpty();
	}

	@Test
	void doesNotFlagASmallAmount() {
		assertThat(rule.check(transactionOf("25.00"))).isEmpty();
	}

	private static Transaction transactionOf(String amount) {
		return new Transaction("ACC-1", new BigDecimal(amount), "EUR", "LT", Instant.parse("2026-11-27T10:00:00Z"));
	}

}
