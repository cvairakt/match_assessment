package com.accepted.assessment.service;

import com.accepted.assessment.dto.request.MatchRequest;
import com.accepted.assessment.dto.request.MatchUpdateRequest;
import com.accepted.assessment.dto.response.MatchResponse;
import com.accepted.assessment.entity.Match;
import com.accepted.assessment.exception.BadRequestException;
import com.accepted.assessment.exception.ResourceNotFoundException;
import com.accepted.assessment.mapper.MatchMapper;
import com.accepted.assessment.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchMapper matchMapper;

    @Transactional
    public MatchResponse create(MatchRequest request) {
		if(request.getTeamA().equals(request.getTeamB())) {
			throw new BadRequestException("Team A and Team B cannot be the same");
		}
		if(request.getMatchDate().atTime(request.getMatchTime()).isBefore(LocalDateTime.now())) {
			throw new BadRequestException("Match time cannot be in the past");
		}
        Match match = matchMapper.toEntity(request);
        return matchMapper.toResponse(matchRepository.save(match));
    }

    @Transactional
    public MatchResponse update(Long id, MatchUpdateRequest request) {
		if(request.getMatchDate().atTime(request.getMatchTime()).isBefore(LocalDateTime.now())) {
			throw new BadRequestException("Match time cannot be in the past");
		}
        Match match = findEntityById(id);
        matchMapper.updateEntity(request, match);
        return matchMapper.toResponse(matchRepository.save(match));
    }

    @Transactional
    public void delete(Long id) {
        matchRepository.delete(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public MatchResponse findById(Long id) {
        return matchMapper.toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> findAll(String team) {
		String teamFilter = (team == null || team.isBlank())
			? null
			: team.trim().toLowerCase();
        return matchMapper.toResponseList(matchRepository.search(teamFilter));
    }

    private Match findEntityById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
    }
}