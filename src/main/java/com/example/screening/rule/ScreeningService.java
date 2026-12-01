package com.example.screening.rule;

import java.util.List;
import java.util.Optional;

import com.example.screening.transaction.Transaction;

import org.springframework.stereotype.Service;

@Service
public class ScreeningService {

	private final List<FraudRule> rules;

	// Spring fills this list with every FraudRule bean it finds.
	public ScreeningService(List<FraudRule> rules) {
		this.rules = rules;
	}

	public List<RuleHit> screen(Transaction transaction) {
		return rules.stream()
			.map(rule -> rule.check(transaction))
			.flatMap(Optional::stream)
			.toList();
	}

}
