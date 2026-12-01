package com.example.screening.transaction;

import org.springframework.stereotype.Service;

@Service
public class TransactionService {

	private final TransactionRepository repository;

	public TransactionService(TransactionRepository repository) {
		this.repository = repository;
	}

	public TransactionResponse create(CreateTransactionRequest request) {
		Transaction saved = repository.save(request.toEntity());
		return TransactionResponse.from(saved);
	}

}
