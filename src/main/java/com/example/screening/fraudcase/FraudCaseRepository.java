package com.example.screening.fraudcase;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudCaseRepository extends JpaRepository<FraudCase, Long> {

	@EntityGraph(attributePaths = { "transaction", "ruleHits" })
	List<FraudCase> findAllByOrderByIdAsc();

	@EntityGraph(attributePaths = { "transaction", "ruleHits" })
	List<FraudCase> findByStatusOrderByIdAsc(CaseStatus status);

}
