package com.example.screening.transaction;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions") // TRANSACTION is a reserved word in SQL
public class Transaction {

	@Id
	@GeneratedValue
	private Long id;

	@Column(nullable = false)
	private String accountId;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false, length = 3)
	private String currency;

	@Column(nullable = false, length = 2)
	private String country;

	@Column(nullable = false)
	private Instant occurredAt;

	protected Transaction() {
		// for JPA
	}

	public Transaction(String accountId, BigDecimal amount, String currency, String country, Instant occurredAt) {
		this.accountId = accountId;
		this.amount = amount;
		this.currency = currency;
		this.country = country;
		this.occurredAt = occurredAt;
	}

	public Long getId() {
		return id;
	}

	public String getAccountId() {
		return accountId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getCurrency() {
		return currency;
	}

	public String getCountry() {
		return country;
	}

	public Instant getOccurredAt() {
		return occurredAt;
	}

}
