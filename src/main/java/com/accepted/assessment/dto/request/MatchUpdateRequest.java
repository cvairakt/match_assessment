package com.accepted.assessment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class MatchUpdateRequest {

    @NotBlank(message = "description is required")
    private String description;

    @NotNull(message = "matchDate is required")
    private LocalDate matchDate;

    @NotNull(message = "matchTime is required")
    private LocalTime matchTime;

}