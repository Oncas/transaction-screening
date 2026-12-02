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
		given(service.list(CaseStatus.OPEN)).willReturn(List.of(new FraudCaseResponse(
				7L, CaseStatus.OPEN, 1L, "ACC-1", new BigDecimal("20000.00"), "EUR", "LT",
				Instant.parse("2026-11-27T10:00:00Z"), List.of(new RuleHit("LARGE_AMOUNT", "too large")))));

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
	void unknownStatusReturns400() {
		assertThat(mvc.get().uri("/cases?status=NOPE")).hasStatus(HttpStatus.BAD_REQUEST);

		verifyNoInteractions(service);
	}

}
