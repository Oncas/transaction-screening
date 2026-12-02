package com.example.screening.fraudcase;

public class InvalidStatusChangeException extends RuntimeException {

	public InvalidStatusChangeException(CaseStatus from, CaseStatus to) {
		super("A case cannot move from " + from + " to " + to);
	}

}
