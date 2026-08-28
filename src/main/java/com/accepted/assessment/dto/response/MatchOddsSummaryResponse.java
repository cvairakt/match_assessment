package com.accepted.assessment.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Compact representation used when odds are nested inside a match response.
 * The parent matchId is already known, so it is intentionally omitted.
 */
@Getter
@Setter
public class MatchOddsSummaryResponse {

    private Long id;
    private String specifier;
    private BigDecimal odd;
}