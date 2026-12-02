package com.example.screening.transaction;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
		Long id,
		String accountId,
		BigDecimal amount,
		String currency,
		String country,
		Instant occurredAt) {

	static TransactionResponse from(Transaction transaction) {
		return new TransactionResponse(
				transaction.getId(),
				transaction.getAccountId(),
				transaction.getAmount(),
				transaction.getCurrency(),
				transaction.getCountry(),
				transaction.getOccurredAt());
	}

}
