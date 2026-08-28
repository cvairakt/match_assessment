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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchOddsServiceTest {

    @Mock
    private MatchOddsRepository matchOddsRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchOddsMapper matchOddsMapper;

    @InjectMocks
    private MatchOddsService matchOddsService;

    private static final BigDecimal ODD = new BigDecimal("1.50");

    private static final String SPECIFIER_X = "X";

    @Test
    void create_createsOdds() {
        Long matchId = 1L;
        Match match = match(matchId);
        MatchOddsResponse response = new MatchOddsResponse();

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(matchOddsRepository.findByMatchIdAndSpecifier(matchId, Specifier.X)).thenReturn(Optional.empty());
        when(matchOddsRepository.save(org.mockito.ArgumentMatchers.any(MatchOdds.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(matchOddsMapper.toResponse(org.mockito.ArgumentMatchers.any(MatchOdds.class))).thenReturn(response);

        MatchOddsResponse result = matchOddsService.create(matchId, SPECIFIER_X, ODD);

        assertThat(result).isSameAs(response);
        ArgumentCaptor<MatchOdds> captor = ArgumentCaptor.forClass(MatchOdds.class);
        verify(matchOddsRepository).save(captor.capture());
        MatchOdds saved = captor.getValue();
        assertThat(saved.getMatch()).isSameAs(match);
        assertThat(saved.getSpecifier()).isEqualTo(Specifier.X);
        assertThat(saved.getOdd()).isEqualByComparingTo(ODD);
    }

    @Test
    void create_throwsWhenSpecifierInvalid() {
        Long matchId = 1L;

        assertThatThrownBy(() -> matchOddsService.create(matchId, "5", ODD))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("specifier must be one of 1, X, 2");
    }

    @Test
    void create_throwsWhenMatchMissing() {
        Long matchId = 99L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.create(matchId, SPECIFIER_X, ODD))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found");
    }

    @Test
    void create_throwsWhenMatchInPast() {
        Long matchId = 1L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(matchInPast(matchId)));

        assertThatThrownBy(() -> matchOddsService.create(matchId, SPECIFIER_X, ODD))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Odds cannot be edited for a match in the past");
    }

    @Test
    void create_throwsWhenSpecifierAlreadyExists() {
        Long matchId = 1L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findByMatchIdAndSpecifier(matchId, Specifier.X))
                .thenReturn(Optional.of(new MatchOdds()));

        assertThatThrownBy(() -> matchOddsService.create(matchId, SPECIFIER_X, ODD))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exist");
    }

    @Test
    void create_thrownWhenMatchToday() {
        Long matchId = 1L;
        Match match = match(matchId);
        match.setMatchDate(LocalDate.now());
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(matchOddsRepository.findByMatchIdAndSpecifier(matchId, Specifier.X)).thenReturn(Optional.empty());
        when(matchOddsRepository.save(org.mockito.ArgumentMatchers.any(MatchOdds.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(matchOddsMapper.toResponse(org.mockito.ArgumentMatchers.any(MatchOdds.class))).thenReturn(new MatchOddsResponse());

        matchOddsService.create(matchId, SPECIFIER_X, ODD);

        verify(matchOddsRepository).save(org.mockito.ArgumentMatchers.any(MatchOdds.class));
    }

    @Test
    void update_updatesExistingOdds() {
        Long matchId = 1L;
        Long oddsId = 10L;
        MatchOdds odds = new MatchOdds();
        odds.setMatch(match(matchId));
        odds.setOdd(new BigDecimal("1.10"));
        MatchOddsResponse response = new MatchOddsResponse();

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.of(odds));
        when(matchOddsRepository.save(odds)).thenReturn(odds);
        when(matchOddsMapper.toResponse(odds)).thenReturn(response);

        MatchOddsResponse result = matchOddsService.update(matchId, oddsId, ODD);

        assertThat(result).isSameAs(response);
        assertThat(odds.getOdd()).isEqualByComparingTo(ODD);
    }

    @Test
    void update_throwsWhenOddsMissing() {
        Long matchId = 1L;
        Long oddsId = 99L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.update(matchId, oddsId, ODD))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match odds not found");
    }

    @Test
    void update_throwsWhenOwnedByAnotherMatch() {
        Long matchId = 1L;
        Long otherMatchId = 2L;
        Long oddsId = 10L;
        MatchOdds odds = new MatchOdds();
        odds.setMatch(match(otherMatchId));

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.of(odds));

        assertThatThrownBy(() -> matchOddsService.update(matchId, oddsId, ODD))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match odds not found");
    }

    @Test
    void update_throwsWhenMatchInPast() {
        Long matchId = 1L;
        Long oddsId = 10L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(matchInPast(matchId)));

        assertThatThrownBy(() -> matchOddsService.update(matchId, oddsId, ODD))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Odds cannot be edited for a match in the past");
    }

    @Test
    void delete_deletesExistingOdds() {
        Long matchId = 1L;
        Long oddsId = 10L;
        MatchOdds odds = new MatchOdds();
        odds.setMatch(match(matchId));
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.of(odds));

        matchOddsService.delete(matchId, oddsId);

        verify(matchOddsRepository).delete(odds);
    }

    @Test
    void delete_throwsWhenOddsMissing() {
        Long matchId = 1L;
        Long oddsId = 99L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.delete(matchId, oddsId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match odds not found");
    }

    @Test
    void delete_throwsWhenOwnedByAnotherMatch() {
        Long matchId = 1L;
        Long otherMatchId = 2L;
        Long oddsId = 10L;
        MatchOdds odds = new MatchOdds();
        odds.setMatch(match(otherMatchId));

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match(matchId)));
        when(matchOddsRepository.findById(oddsId)).thenReturn(Optional.of(odds));

        assertThatThrownBy(() -> matchOddsService.delete(matchId, oddsId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match odds not found");
    }

    @Test
    void delete_throwsWhenMatchInPast() {
        Long matchId = 1L;
        Long oddsId = 10L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(matchInPast(matchId)));

        assertThatThrownBy(() -> matchOddsService.delete(matchId, oddsId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Odds cannot be edited for a match in the past");
    }

    @Test
    void findByMatchId_returnsOddsOfMatch() {
        Long matchId = 1L;
        List<MatchOdds> odds = List.of(new MatchOdds());
        List<MatchOddsResponse> responses = List.of(new MatchOddsResponse());

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(new Match()));
        when(matchOddsRepository.findByMatchIdOrderByIdAsc(matchId)).thenReturn(odds);
        when(matchOddsMapper.toResponseList(odds)).thenReturn(responses);

        assertThat(matchOddsService.findByMatchId(matchId)).isSameAs(responses);
    }

    @Test
    void findByMatchId_throwsWhenMatchMissing() {
        Long matchId = 99L;
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchOddsService.findByMatchId(matchId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found");
    }

    private Match match(Long id) {
        Match match = new Match();
        match.setId(id);
        match.setMatchDate(LocalDate.now().plusDays(30));
        match.setMatchTime(LocalTime.MAX);
        return match;
    }

    private Match matchInPast(Long id) {
        Match match = match(id);
        match.setMatchDate(LocalDate.now().minusDays(1));
        match.setMatchTime(LocalTime.NOON);
        return match;
    }
}