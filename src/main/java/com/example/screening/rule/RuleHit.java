package com.example.screening.rule;

import jakarta.persistence.Embeddable;

@Embeddable
public record RuleHit(String rule, String reason) {

}
