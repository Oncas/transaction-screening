package com.example.screening.rule;

import java.util.Optional;

import com.example.screening.transaction.Transaction;

public interface FraudRule {

	Optional<RuleHit> check(Transaction transaction);

}
