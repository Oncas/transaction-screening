package com.example.screening.rule;

import java.util.Optional;

import com.example.screening.transaction.Transaction;

/**
 * One check that can flag a transaction as suspicious. Every implementation
 * that is a Spring bean runs on each new transaction, so adding a rule means
 * adding a class, without touching existing code.
 */
public interface FraudRule {

	Optional<RuleHit> check(Transaction transaction);

}
