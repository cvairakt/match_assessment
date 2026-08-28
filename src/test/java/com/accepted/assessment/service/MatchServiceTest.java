package com.accepted.assessment.service;

import com.accepted.assessment.dto.request.MatchRequest;
import com.accepted.assessment.dto.request.MatchUpdateRequest;
import com.accepted.assessment.dto.response.MatchResponse;
import com.accepted.assessment.entity.Match;
import com.accepted.assessment.exception.BadRequestException;
import com.accepted.assessment.exception.ResourceNotFoundException;
import com.accepted.assessment.mapper.MatchMapper;
import com.accepted.assessment.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchMapper matchMapper;

	@InjectMocks
    private MatchService matchService;

    private MatchRequest validRequest() {
        MatchRequest request = new MatchRequest();
        request.setDescription("OSFP-PAO");
        request.setMatchDate(LocalDate.now().plusDays(30));
        request.setMatchTime(LocalTime.MAX);
        request.setTeamA("OSFP");
        request.setTeamB("PAO");
        request.setSport("1");
        return request;
    }

    private MatchUpdateRequest validUpdateRequest() {
        MatchUpdateRequest request = new MatchUpdateRequest();
        request.setDescription("OSFP-PAO");
        request.setMatchDate(LocalDate.now().plusDays(30));
        request.setMatchTime(LocalTime.MAX);
        return request;
    }

    @Test
    void create_delegatesMappingAndPersists() {
        MatchRequest request = validRequest();
        Match match = new Match();
        MatchResponse response = new MatchResponse();

        when(matchMapper.toEntity(request)).thenReturn(match);
        when(matchRepository.save(match)).thenReturn(match);
        when(matchMapper.toResponse(match)).thenReturn(response);

        MatchResponse result = matchService.create(request);

        assertThat(result).isSameAs(response);
        verify(matchRepository).save(match);
    }

    @Test
    void create_futureDateWithPassedClockTime_isAllowed() {
        MatchRequest request = validRequest();
        request.setMatchDate(LocalDate.now().plusDays(1));
        request.setMatchTime(LocalTime.MIN);
        Match match = new Match();

        when(matchMapper.toEntity(request)).thenReturn(match);
        when(matchRepository.save(match)).thenReturn(match);
        when(matchMapper.toResponse(match)).thenReturn(new MatchResponse());

        matchService.create(request);

        verify(matchRepository).save(match);
    }

    @Test
    void create_dateAndTimeInPast_throwsBadRequest() {
        MatchRequest request = validRequest();
        request.setMatchDate(LocalDate.now().minusDays(1));
        request.setMatchTime(LocalTime.NOON);

        assertThatThrownBy(() -> matchService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match time cannot be in the past");
    }

    @Test
    void update_futureDateWithPassedClockTime_isAllowed() {
        Long id = 1L;
        MatchUpdateRequest request = validUpdateRequest();
        request.setMatchDate(LocalDate.now().plusDays(1));
        request.setMatchTime(LocalTime.MIN);
        Match match = new Match();

        when(matchRepository.findById(id)).thenReturn(Optional.of(match));
        when(matchRepository.save(match)).thenReturn(match);
        when(matchMapper.toResponse(match)).thenReturn(new MatchResponse());

        matchService.update(id, request);

        verify(matchMapper).updateEntity(request, match);
    }

    @Test
    void update_dateAndTimeInPast_throwsBadRequest() {
        Long id = 1L;
        MatchUpdateRequest request = validUpdateRequest();
        request.setMatchDate(LocalDate.now().minusDays(1));
        request.setMatchTime(LocalTime.NOON);

        assertThatThrownBy(() -> matchService.update(id, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match time cannot be in the past");
    }

    @Test
    void update_updatesExistingEntity() {
        Long id = 1L;
        MatchUpdateRequest request = validUpdateRequest();
        Match match = new Match();
        MatchResponse response = new MatchResponse();

        when(matchRepository.findById(id)).thenReturn(Optional.of(match));
        when(matchRepository.save(match)).thenReturn(match);
        when(matchMapper.toResponse(match)).thenReturn(response);

        MatchResponse result = matchService.update(id, request);

        assertThat(result).isSameAs(response);
        verify(matchMapper).updateEntity(request, match);
    }

    @Test
    void update_throwsWhenMatchMissing() {
        Long id = 99L;
        when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.update(id, validUpdateRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found");
    }

    @Test
    void delete_deletesExistingMatch() {
        Long id = 1L;
        Match match = new Match();
        when(matchRepository.findById(id)).thenReturn(Optional.of(match));

        matchService.delete(id);

        verify(matchRepository).delete(match);
    }

    @Test
    void delete_throwsWhenMatchMissing() {
        Long id = 99L;
        when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_returnsResponse() {
        Long id = 1L;
        Match match = new Match();
        MatchResponse response = new MatchResponse();

        when(matchRepository.findById(id)).thenReturn(Optional.of(match));
        when(matchMapper.toResponse(match)).thenReturn(response);

        MatchResponse result = matchService.findById(id);

        assertThat(result).isSameAs(response);
    }

    @Test
    void findById_throwsWhenMissing() {
        Long id = 99L;
        when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found");
    }

    @Test
    void findAll_withoutFilters_returnsAllMapped() {
        List<Match> matches = List.of(new Match(), new Match());
        List<MatchResponse> responses = List.of(new MatchResponse(), new MatchResponse());

        when(matchRepository.search(null)).thenReturn(matches);
        when(matchMapper.toResponseList(matches)).thenReturn(responses);

        assertThat(matchService.findAll(null)).isSameAs(responses);
    }

    @Test
    void findAll_withTeam_delegatesToSearch() {
        List<Match> matches = List.of(new Match());
        List<MatchResponse> responses = List.of(new MatchResponse());

        when(matchRepository.search("osfp")).thenReturn(matches);
        when(matchMapper.toResponseList(matches)).thenReturn(responses);

        assertThat(matchService.findAll("OSFP")).isSameAs(responses);
    }

    @Test
    void findAll_withBlankTeam_treatsAsNull() {
        List<Match> matches = List.of(new Match());
        List<MatchResponse> responses = List.of(new MatchResponse());

        when(matchRepository.search(null)).thenReturn(matches);
        when(matchMapper.toResponseList(matches)).thenReturn(responses);

        assertThat(matchService.findAll("   ")).isSameAs(responses);
    }
}