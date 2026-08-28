package com.accepted.assessment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Payload used to update the odd coefficient of an existing match odds row.
 * The match and odds are identified by the request path.
 */
@Getter
@Setter
public class MatchOddsUpdateRequest {

    @NotNull(message = "odd is required")
    @DecimalMin(value = "1.00", inclusive = false, message = "odd must be greater than 1")
    private BigDecimal odd;
}