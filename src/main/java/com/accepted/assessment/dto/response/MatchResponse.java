package com.accepted.assessment.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MatchResponse {

    private Long id;
    private String description;
	@JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate matchDate;
	@JsonFormat(pattern = "HH:mm")
	private LocalTime matchTime;
    private String teamA;
    private String teamB;
    private String sport;
    private List<MatchOddsSummaryResponse> odds = new ArrayList<>();
}