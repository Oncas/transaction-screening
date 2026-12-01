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
		long earlier = repository.countByAccountIdAndOccurredAtBetween(transaction.getAccountId(),
				transaction.getOccurredAt().minus(WINDOW), transaction.getOccurredAt());
		if (earlier < MAX_TRANSACTIONS) {
			return Optional.empty();
		}
		return Optional.of(new RuleHit("VELOCITY", (earlier + 1) + " transactions from account "
				+ transaction.getAccountId() + " within " + WINDOW.toMinutes() + " minutes"));
	}

}
