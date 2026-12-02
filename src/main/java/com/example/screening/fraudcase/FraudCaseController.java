package com.example.screening.fraudcase;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cases")
public class FraudCaseController {

	private final FraudCaseService service;

	public FraudCaseController(FraudCaseService service) {
		this.service = service;
	}

	@GetMapping
	public List<FraudCaseResponse> list(@RequestParam(required = false) CaseStatus status) {
		return service.list(status);
	}

	@PatchMapping("/{id}")
	public FraudCaseResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeCaseStatusRequest request) {
		return service.changeStatus(id, request.status());
	}

}
