package com.example.screening.fraudcase;

public enum CaseStatus {

	OPEN, IN_REVIEW, CLOSED;

	public boolean canMoveTo(CaseStatus next) {
		return switch (this) {
			case OPEN -> next == IN_REVIEW;
			case IN_REVIEW -> next == CLOSED;
			case CLOSED -> false;
		};
	}

}
