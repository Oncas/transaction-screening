package com.example.screening.transaction;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreateTransactionRequest(
		@NotBlank String accountId,
		// Same limits as the amount column, so a third decimal is rejected
		// instead of being rounded away by the database.
		@NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount,
		@NotNull @Pattern(regexp = "[A-Z]{3}") String currency,
		@NotNull @Pattern(regexp = "[A-Z]{2}") String country,
		@NotNull @PastOrPresent Instant occurredAt) {

	Transaction toEntity() {
		return new Transaction(accountId, amount, currency, country, occurredAt);
	}

}
