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
		String accountId = transaction.getAccountId();
		String country = transaction.getCountry();
		if (!repository.existsByAccountId(accountId) || repository.existsByAccountIdAndCountry(accountId, country)) {
			return Optional.empty();
		}
		return Optional.of(new RuleHit("NEW_COUNTRY",
				"Account " + accountId + " has no earlier transactions from " + country));
	}

}
