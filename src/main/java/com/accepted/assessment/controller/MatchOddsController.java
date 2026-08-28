package com.accepted.assessment.controller;

import com.accepted.assessment.dto.request.MatchOddsCreateRequest;
import com.accepted.assessment.dto.request.MatchOddsUpdateRequest;
import com.accepted.assessment.dto.response.MatchOddsResponse;
import com.accepted.assessment.service.MatchOddsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/matches/{matchId}/odds")
public class MatchOddsController {

    private final MatchOddsService matchOddsService;

    @GetMapping
    public List<MatchOddsResponse> findOddsByMatchId(@PathVariable Long matchId) {
        return matchOddsService.findByMatchId(matchId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchOddsResponse createOdds(@PathVariable Long matchId,
                                        @Valid @RequestBody MatchOddsCreateRequest request) {
        return matchOddsService.create(matchId, request.getSpecifier(), request.getOdd());
    }

    @PutMapping("/{oddsId}")
    public MatchOddsResponse updateOdds(@PathVariable Long matchId,
                                        @PathVariable Long oddsId,
                                        @Valid @RequestBody MatchOddsUpdateRequest request) {
        return matchOddsService.update(matchId, oddsId, request.getOdd());
    }

    @DeleteMapping("/{oddsId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOdds(@PathVariable Long matchId, @PathVariable Long oddsId) {
        matchOddsService.delete(matchId, oddsId);
    }
}