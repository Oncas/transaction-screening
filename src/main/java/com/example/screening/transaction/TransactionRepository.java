package com.example.screening.transaction;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	long countByAccountIdAndOccurredAtBetween(String accountId, Instant from, Instant to);

	boolean existsByAccountId(String accountId);

	boolean existsByAccountIdAndCountry(String accountId, String country);

}
