package com.example.screening.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.screening.rule.RuleHit;

public record TransactionResponse(
		Long id,
		String accountId,
		BigDecimal amount,
		String currency,
		String country,
		Instant occurredAt,
		List<RuleHit> ruleHits) {

	static TransactionResponse from(Transaction transaction, List<RuleHit> ruleHits) {
		return new TransactionResponse(
				transaction.getId(),
				transaction.getAccountId(),
				transaction.getAmount(),
				transaction.getCurrency(),
				transaction.getCountry(),
				transaction.getOccurredAt(),
				ruleHits);
	}

}
