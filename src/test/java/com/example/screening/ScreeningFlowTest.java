package com.example.screening;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.screening.fraudcase.FraudCaseRepository;
import com.example.screening.transaction.TransactionRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class ScreeningFlowTest {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	FraudCaseRepository fraudCases;

	@Autowired
	TransactionRepository transactions;

	@AfterEach
	void deleteEverything() {
		fraudCases.deleteAll();
		transactions.deleteAll();
	}

	@Test
	void flaggedTransactionOpensACase() {
		postTransaction("20000.00");

		assertThat(fraudCases.count()).isEqualTo(1);
	}

	@Test
	void openCasesShowTheirTransactionAndEveryRuleThatHit() {
		postTransaction("20000.00");

		assertThat(mvc.get().uri("/cases?status=OPEN"))
			.hasStatus(HttpStatus.OK)
			.bodyJson()
			.isLenientlyEqualTo("""
					[{"status": "OPEN", "accountId": "ACC-1", "amount": 20000.00,
					  "ruleHits": [{"rule": "LARGE_AMOUNT"}]}]
					""");
	}

	@Test
	void anInvestigatorWorksACaseThroughToClosed() {
		postTransaction("20000.00");
		Long caseId = fraudCases.findAll().getFirst().getId();

		assertThat(changeStatus(caseId, "CLOSED")).hasStatus(HttpStatus.CONFLICT);
		assertThat(changeStatus(caseId, "IN_REVIEW")).hasStatus(HttpStatus.OK);
		assertThat(changeStatus(caseId, "CLOSED")).hasStatus(HttpStatus.OK);
		assertThat(changeStatus(caseId, "OPEN")).hasStatus(HttpStatus.CONFLICT);

		assertThat(mvc.get().uri("/cases?status=CLOSED"))
			.bodyJson()
			.extractingPath("$[0].id")
			.isEqualTo(caseId.intValue());
	}

	@Test
	void cleanTransactionOpensNoCase() {
		postTransaction("25.00");

		assertThat(fraudCases.count()).isZero();
	}

	@Test
	void senderIsNotToldWhichRulesHit() {
		assertThat(transactionRequest("20000.00"))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.doesNotHavePath("$.ruleHits");
	}

	private void postTransaction(String amount) {
		assertThat(transactionRequest(amount)).hasStatus(HttpStatus.CREATED);
	}

	private MockMvcTester.MockMvcRequestBuilder changeStatus(Long caseId, String status) {
		return mvc.patch()
			.uri("/cases/{id}", caseId)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"status": "%s"}
					""".formatted(status));
	}

	private MockMvcTester.MockMvcRequestBuilder transactionRequest(String amount) {
		return mvc.post()
			.uri("/transactions")
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"accountId": "ACC-1", "amount": %s, "currency": "EUR",
					 "country": "LT", "occurredAt": "2026-11-27T10:00:00Z"}
					""".formatted(amount));
	}

}
