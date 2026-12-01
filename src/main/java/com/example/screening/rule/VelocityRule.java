package com.example.screening.rule;

import java.time.Duration;
import java.util.Optional;

import com.example.screening.transaction.Transaction;
import com.example.screening.transaction.TransactionRepository;

import org.springframework.stereotype.Component;

@Component
public class VelocityRule implements FraudRule {

	static final int MAX_TRANSACTIONS = 5;

	static final Duration WINDOW = Duration.ofMinutes(10);

	private final TransactionRepository repository;

	public VelocityRule(TransactionRepository repository) {
		this.repository = repository;
	}

	@Override
	public Optional<RuleHit> check(Transaction transaction) {
		return Optional.empty();
	}

}
