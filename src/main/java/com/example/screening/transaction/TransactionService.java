package com.example.screening.transaction;

import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.rule.ScreeningService;

import org.springframework.stereotype.Service;

@Service
public class TransactionService {

	private final TransactionRepository repository;

	private final ScreeningService screening;

	public TransactionService(TransactionRepository repository, ScreeningService screening) {
		this.repository = repository;
		this.screening = screening;
	}

	public TransactionResponse create(CreateTransactionRequest request) {
		Transaction saved = repository.save(request.toEntity());
		List<RuleHit> hits = screening.screen(saved);
		return TransactionResponse.from(saved, hits);
	}

}
