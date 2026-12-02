package com.example.screening.transaction;

import java.util.List;

import com.example.screening.fraudcase.FraudCaseService;
import com.example.screening.rule.RuleHit;
import com.example.screening.rule.ScreeningService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

	private final TransactionRepository repository;

	private final ScreeningService screening;

	private final FraudCaseService fraudCases;

	public TransactionService(TransactionRepository repository, ScreeningService screening,
			FraudCaseService fraudCases) {
		this.repository = repository;
		this.screening = screening;
		this.fraudCases = fraudCases;
	}

	@Transactional
	public TransactionResponse create(CreateTransactionRequest request) {
		Transaction unsaved = request.toEntity();
		List<RuleHit> hits = screening.screen(unsaved);
		Transaction saved = repository.save(unsaved);
		if (!hits.isEmpty()) {
			fraudCases.open(saved, hits);
		}
		return TransactionResponse.from(saved, hits);
	}

}
