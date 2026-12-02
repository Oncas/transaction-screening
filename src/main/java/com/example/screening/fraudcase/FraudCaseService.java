package com.example.screening.fraudcase;

import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.transaction.Transaction;

import org.springframework.stereotype.Service;

@Service
public class FraudCaseService {

	private final FraudCaseRepository repository;

	public FraudCaseService(FraudCaseRepository repository) {
		this.repository = repository;
	}

	public void open(Transaction transaction, List<RuleHit> ruleHits) {
		repository.save(new FraudCase(transaction, ruleHits));
	}

}
