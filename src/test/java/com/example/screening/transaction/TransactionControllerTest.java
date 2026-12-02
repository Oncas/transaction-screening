package com.example.screening.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

	@Autowired
	MockMvcTester mvc;

	@MockitoBean
	TransactionService service;

	@Test
	void validTransactionReturns201WithTheSavedTransaction() {
		given(service.create(any())).willReturn(new TransactionResponse(
				1L, "ACC-1", new BigDecimal("250.00"), "EUR", "LT", Instant.parse("2026-11-27T10:00:00Z")));

		assertThat(post("""
				{"accountId": "ACC-1", "amount": 250.00, "currency": "EUR",
				 "country": "LT", "occurredAt": "2026-11-27T10:00:00Z"}
				"""))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.id")
			.isEqualTo(1);
	}

	@Test
	void missingAmountReturns400() {
		assertThat(post("""
				{"accountId": "ACC-1", "currency": "EUR",
				 "country": "LT", "occurredAt": "2026-11-27T10:00:00Z"}
				"""))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.isLenientlyEqualTo("""
					{"status": 400, "errors": ["amount: must not be null"]}
					""");

		verifyNoInteractions(service);
	}

	@Test
	void malformedJsonReturns400AsAProblemDetail() {
		assertThat(post("{not json"))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.hasContentType("application/problem+json");
	}

	@Test
	void lowercaseCurrencyReturns400() {
		assertThat(post("""
				{"accountId": "ACC-1", "amount": 250.00, "currency": "eur",
				 "country": "LT", "occurredAt": "2026-11-27T10:00:00Z"}
				"""))
			.hasStatus(HttpStatus.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	private MockMvcTester.MockMvcRequestBuilder post(String json) {
		return mvc.post().uri("/transactions").contentType(MediaType.APPLICATION_JSON).content(json);
	}

}
