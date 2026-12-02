package com.example.screening.fraudcase;

import java.util.ArrayList;
import java.util.List;

import com.example.screening.rule.RuleHit;
import com.example.screening.transaction.Transaction;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "fraud_cases")
public class FraudCase {

	@Id
	@GeneratedValue
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "transaction_id", nullable = false, unique = true)
	private Transaction transaction;

	@ElementCollection
	@CollectionTable(name = "fraud_case_rule_hits", joinColumns = @JoinColumn(name = "fraud_case_id"))
	private List<RuleHit> ruleHits = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CaseStatus status;

	protected FraudCase() {
	}

	public FraudCase(Transaction transaction, List<RuleHit> ruleHits) {
		this.transaction = transaction;
		this.ruleHits = new ArrayList<>(ruleHits);
		this.status = CaseStatus.OPEN;
	}

	public void moveTo(CaseStatus next) {
		if (!status.canMoveTo(next)) {
			throw new InvalidStatusChangeException(status, next);
		}
		status = next;
	}

	public Long getId() {
		return id;
	}

	public Transaction getTransaction() {
		return transaction;
	}

	public List<RuleHit> getRuleHits() {
		return List.copyOf(ruleHits);
	}

	public CaseStatus getStatus() {
		return status;
	}

}
