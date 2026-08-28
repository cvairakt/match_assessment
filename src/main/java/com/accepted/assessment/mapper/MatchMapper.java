package com.accepted.assessment.mapper;

import com.accepted.assessment.dto.request.MatchRequest;
import com.accepted.assessment.dto.request.MatchUpdateRequest;
import com.accepted.assessment.dto.response.MatchResponse;
import com.accepted.assessment.entity.Match;
import com.accepted.assessment.entity.Sport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * Maps between {@link Match} entities and their request/response DTOs.
 */
@Mapper(componentModel = "spring", uses = MatchOddsMapper.class)
public interface MatchMapper {

    /**
     * Maps a request to a new entity.
     *
     * @param request the request payload
     * @return a transient entity (id not set)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "odds", ignore = true)
    Match toEntity(MatchRequest request);

    /**
     * Updates the mutable fields of an existing entity from an update request.
     * Teams, sport, id and odds are preserved.
     *
     * @param request the update payload (description, date, time only)
     * @param match   the entity to update (teams, sport, id and odds are preserved)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sport", ignore = true)
    @Mapping(target = "teamA", ignore = true)
    @Mapping(target = "teamB", ignore = true)
    @Mapping(target = "odds", ignore = true)
    void updateEntity(MatchUpdateRequest request, @MappingTarget Match match);

    /**
     * Maps an entity to its API representation including its odds.
     *
     * @param match the entity, may be {@code null}
     * @return the response DTO
     */
    @Mapping(target = "sport", source = "sport.code")
    @Mapping(target = "odds", source = "odds")
    MatchResponse toResponse(Match match);

    List<MatchResponse> toResponseList(List<Match> matches);

    default Sport sportFromCode(String code) {
        return Sport.fromCode(code);
    }
}