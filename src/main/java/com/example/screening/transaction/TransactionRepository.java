package com.example.screening.transaction;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data builds each query from the method name.
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	// Both ends of the range are included.
	long countByAccountIdAndOccurredAtBetween(String accountId, Instant from, Instant to);

	boolean existsByAccountId(String accountId);

	boolean existsByAccountIdAndCountry(String accountId, String country);

}
