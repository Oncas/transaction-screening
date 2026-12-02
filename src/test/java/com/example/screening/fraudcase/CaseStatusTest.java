package com.example.screening.fraudcase;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CaseStatusTest {

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
			"OPEN,      IN_REVIEW",
			"IN_REVIEW, CLOSED" })
	void allowsTheNextStepOfTheFlow(CaseStatus from, CaseStatus to) {
		assertThat(from.canMoveTo(to)).isTrue();
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
			"OPEN,      OPEN",
			"OPEN,      CLOSED",
			"IN_REVIEW, OPEN",
			"IN_REVIEW, IN_REVIEW",
			"CLOSED,    OPEN",
			"CLOSED,    IN_REVIEW",
			"CLOSED,    CLOSED" })
	void rejectsEveryOtherMove(CaseStatus from, CaseStatus to) {
		assertThat(from.canMoveTo(to)).isFalse();
	}

}
