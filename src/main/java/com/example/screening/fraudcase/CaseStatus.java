package com.example.screening.fraudcase;

public enum CaseStatus {

	OPEN, IN_REVIEW, CLOSED;

	public boolean canMoveTo(CaseStatus next) {
		return false;
	}

}
