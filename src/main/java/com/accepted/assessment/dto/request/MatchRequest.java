package com.accepted.assessment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class MatchRequest {

    @NotBlank(message = "description is required")
    private String description;

    @NotNull(message = "matchDate is required")
    private LocalDate matchDate;

    @NotNull(message = "matchTime is required")
    private LocalTime matchTime;

    @NotBlank(message = "teamA is required")
    private String teamA;

    @NotBlank(message = "teamB is required")
    private String teamB;

    @NotBlank(message = "sport is required")
    @Pattern(regexp = "^([12])$", message = "sport must be one of 1, 2")
    private String sport;

}