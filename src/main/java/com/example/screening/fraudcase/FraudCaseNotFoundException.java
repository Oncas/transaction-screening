package com.example.screening.fraudcase;

public class FraudCaseNotFoundException extends RuntimeException {

	public FraudCaseNotFoundException(Long id) {
		super("Fraud case " + id + " does not exist");
	}

}
