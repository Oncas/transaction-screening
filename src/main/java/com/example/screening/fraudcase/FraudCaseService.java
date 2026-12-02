package com.example.screening.fraudcase;

import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.transaction.Transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudCaseService {

	private final FraudCaseRepository repository;

	public FraudCaseService(FraudCaseRepository repository) {
		this.repository = repository;
	}

	public void open(Transaction transaction, List<RuleHit> ruleHits) {
		repository.save(new FraudCase(transaction, ruleHits));
	}

	@Transactional(readOnly = true)
	public List<FraudCaseResponse> list(CaseStatus statusOrNullForAll) {
		List<FraudCase> cases = statusOrNullForAll == null
				? repository.findAllByOrderByIdAsc()
				: repository.findByStatusOrderByIdAsc(statusOrNullForAll);
		return cases.stream().map(FraudCaseResponse::from).toList();
	}

	@Transactional
	public FraudCaseResponse changeStatus(Long id, CaseStatus next) {
		FraudCase fraudCase = repository.findById(id).orElseThrow(() -> new FraudCaseNotFoundException(id));
		fraudCase.moveTo(next);
		return FraudCaseResponse.from(fraudCase);
	}

}
