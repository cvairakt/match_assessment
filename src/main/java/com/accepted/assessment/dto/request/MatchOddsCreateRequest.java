package com.accepted.assessment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Payload used to create a new odd for a match.
 * The match is identified by the request path.
 */
@Getter
@Setter
public class MatchOddsCreateRequest {

    @NotBlank(message = "specifier is required")
    @Pattern(regexp = "^(1|X|2)$", message = "specifier must be one of 1, X, 2")
    private String specifier;

    @NotNull(message = "odd is required")
    @DecimalMin(value = "1.00", inclusive = false, message = "odd must be greater than 1")
    private BigDecimal odd;
}