package com.example.screening.rule;

import java.math.BigDecimal;
import java.util.Optional;

import com.example.screening.transaction.Transaction;

import org.springframework.stereotype.Component;

@Component
public class LargeAmountRule implements FraudRule {

	static final BigDecimal LIMIT = new BigDecimal("10000.00");

	@Override
	public Optional<RuleHit> check(Transaction transaction) {
		return Optional.empty();
	}

}
