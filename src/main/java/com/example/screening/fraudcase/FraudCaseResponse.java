package com.example.screening.fraudcase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.transaction.Transaction;

public record FraudCaseResponse(
		Long id,
		CaseStatus status,
		Long transactionId,
		String accountId,
		BigDecimal amount,
		String currency,
		String country,
		Instant occurredAt,
		List<RuleHit> ruleHits) {

	static FraudCaseResponse from(FraudCase fraudCase) {
		Transaction transaction = fraudCase.getTransaction();
		return new FraudCaseResponse(
				fraudCase.getId(),
				fraudCase.getStatus(),
				transaction.getId(),
				transaction.getAccountId(),
				transaction.getAmount(),
				transaction.getCurrency(),
				transaction.getCountry(),
				transaction.getOccurredAt(),
				fraudCase.getRuleHits());
	}

}
