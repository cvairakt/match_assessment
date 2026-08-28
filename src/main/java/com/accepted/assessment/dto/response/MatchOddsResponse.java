package com.accepted.assessment.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MatchOddsResponse {

    private Long id;
    private Long matchId;
    private String specifier;
    private BigDecimal odd;
}