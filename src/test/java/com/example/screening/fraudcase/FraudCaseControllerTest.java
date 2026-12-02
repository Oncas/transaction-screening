package com.example.screening.fraudcase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.screening.rule.RuleHit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(FraudCaseController.class)
class FraudCaseControllerTest {

	@Autowired
	MockMvcTester mvc;

	@MockitoBean
	FraudCaseService service;

	@Test
	void listsCasesWithTheRequestedStatus() {
		given(service.list(CaseStatus.OPEN)).willReturn(List.of(caseWithStatus(CaseStatus.OPEN)));

		assertThat(mvc.get().uri("/cases?status=OPEN"))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$[0].id")
			.isEqualTo(7);
	}

	@Test
	void listsAllCasesWhenNoStatusIsGiven() {
		assertThat(mvc.get().uri("/cases")).hasStatus(HttpStatus.OK);

		then(service).should().list(null);
	}

	@Test
	void unknownStatusFilterReturns400() {
		assertThat(mvc.get().uri("/cases?status=NOPE")).hasStatus(HttpStatus.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	@Test
	void changesTheStatusOfACase() {
		given(service.changeStatus(7L, CaseStatus.IN_REVIEW)).willReturn(caseWithStatus(CaseStatus.IN_REVIEW));

		assertThat(patchCase(7, """
				{"status": "IN_REVIEW"}
				"""))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.status")
			.isEqualTo("IN_REVIEW");
	}

	@Test
	void unknownCaseReturns404() {
		given(service.changeStatus(99L, CaseStatus.IN_REVIEW)).willThrow(new FraudCaseNotFoundException(99L));

		assertThat(patchCase(99, """
				{"status": "IN_REVIEW"}
				"""))
			.hasStatus(HttpStatus.NOT_FOUND)
			.bodyJson()
			.extractingPath("$.detail")
			.isEqualTo("Fraud case 99 does not exist");
	}

	@Test
	void invalidStatusChangeReturns409() {
		given(service.changeStatus(7L, CaseStatus.CLOSED))
			.willThrow(new InvalidStatusChangeException(CaseStatus.OPEN, CaseStatus.CLOSED));

		assertThat(patchCase(7, """
				{"status": "CLOSED"}
				"""))
			.hasStatus(HttpStatus.CONFLICT)
			.bodyJson()
			.extractingPath("$.detail")
			.isEqualTo("A case cannot move from OPEN to CLOSED");
	}

	@Test
	void missingStatusReturns400() {
		assertThat(patchCase(7, "{}")).hasStatus(HttpStatus.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	@Test
	void unknownStatusInTheBodyReturns400() {
		assertThat(patchCase(7, """
				{"status": "NOPE"}
				"""))
			.hasStatus(HttpStatus.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	private MockMvcTester.MockMvcRequestBuilder patchCase(long id, String json) {
		return mvc.patch().uri("/cases/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json);
	}

	private static FraudCaseResponse caseWithStatus(CaseStatus status) {
		return new FraudCaseResponse(7L, status, 1L, "ACC-1", new BigDecimal("20000.00"), "EUR", "LT",
				Instant.parse("2026-11-27T10:00:00Z"), List.of(new RuleHit("LARGE_AMOUNT", "too large")));
	}

}
