package com.accepted.assessment.service;

import com.accepted.assessment.dto.response.MatchOddsResponse;
import com.accepted.assessment.entity.Match;
import com.accepted.assessment.entity.MatchOdds;
import com.accepted.assessment.entity.Specifier;
import com.accepted.assessment.exception.BadRequestException;
import com.accepted.assessment.exception.ConflictException;
import com.accepted.assessment.exception.ResourceNotFoundException;
import com.accepted.assessment.mapper.MatchOddsMapper;
import com.accepted.assessment.repository.MatchOddsRepository;
import com.accepted.assessment.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchOddsService {

    private final MatchOddsRepository matchOddsRepository;
    private final MatchRepository matchRepository;
    private final MatchOddsMapper matchOddsMapper;

    @Transactional
    public MatchOddsResponse create(Long matchId, String specifier, BigDecimal odd) {
        Specifier matchSpecifier = resolveSpecifier(specifier);
        Match match = findMatch(matchId);
        requireMatchNotPast(match);

        if (matchOddsRepository.findByMatchIdAndSpecifier(matchId, matchSpecifier).isPresent()) {
            throw new ConflictException("Odds for specifier " + matchSpecifier.getCode() + " already exist for this match");
        }

        MatchOdds odds = new MatchOdds();
        odds.setMatch(match);
        odds.setSpecifier(matchSpecifier);
        odds.setOdd(odd);

        return matchOddsMapper.toResponse(matchOddsRepository.save(odds));
    }

    @Transactional
    public MatchOddsResponse update(Long matchId, Long oddsId, BigDecimal odd) {
        requireMatchNotPast(findMatch(matchId));
        MatchOdds odds = findOwnedOdds(matchId, oddsId);
        odds.setOdd(odd);
        return matchOddsMapper.toResponse(matchOddsRepository.save(odds));
    }

    @Transactional
    public void delete(Long matchId, Long oddsId) {
        requireMatchNotPast(findMatch(matchId));
        MatchOdds odds = findOwnedOdds(matchId, oddsId);
        matchOddsRepository.delete(odds);
    }

    @Transactional(readOnly = true)
    public List<MatchOddsResponse> findByMatchId(Long matchId) {
        findMatch(matchId);
        return matchOddsMapper.toResponseList(matchOddsRepository.findByMatchIdOrderByIdAsc(matchId));
    }

    private Match findMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
    }

    private Specifier resolveSpecifier(String code) {
        Specifier specifier = Specifier.fromCode(code);
        if (specifier == null) {
            throw new BadRequestException("specifier must be one of 1, X, 2");
        }
        return specifier;
    }

    private void requireMatchNotPast(Match match) {
        if (match.getMatchDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Odds cannot be edited for a match in the past");
        }
    }

    private MatchOdds findOwnedOdds(Long matchId, Long oddsId) {
        MatchOdds odds = matchOddsRepository.findById(oddsId)
                .orElseThrow(() -> new ResourceNotFoundException("Match odds not found"));
        if (!odds.getMatch().getId().equals(matchId)) {
            throw new ResourceNotFoundException("Match odds not found");
        }
        return odds;
    }
}