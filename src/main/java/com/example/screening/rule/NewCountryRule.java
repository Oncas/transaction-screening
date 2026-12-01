package com.example.screening.rule;

import java.util.Optional;

import com.example.screening.transaction.Transaction;
import com.example.screening.transaction.TransactionRepository;

import org.springframework.stereotype.Component;

@Component
public class NewCountryRule implements FraudRule {

	private final TransactionRepository repository;

	public NewCountryRule(TransactionRepository repository) {
		this.repository = repository;
	}

	@Override
	public Optional<RuleHit> check(Transaction transaction) {
		return Optional.empty();
	}

}
