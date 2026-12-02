package com.example.screening.fraudcase;

import jakarta.validation.constraints.NotNull;

public record ChangeCaseStatusRequest(@NotNull CaseStatus status) {

}
