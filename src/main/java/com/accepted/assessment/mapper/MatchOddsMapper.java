package com.accepted.assessment.mapper;

import com.accepted.assessment.dto.response.MatchOddsResponse;
import com.accepted.assessment.dto.response.MatchOddsSummaryResponse;
import com.accepted.assessment.entity.MatchOdds;
import com.accepted.assessment.entity.Specifier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MatchOddsMapper {

    @Mapping(target = "matchId", source = "match.id")
    MatchOddsResponse toResponse(MatchOdds odds);

    List<MatchOddsResponse> toResponseList(List<MatchOdds> odds);

    MatchOddsSummaryResponse toSummaryResponse(MatchOdds odds);

    List<MatchOddsSummaryResponse> toSummaryResponseList(List<MatchOdds> odds);

    default String specifierToCode(Specifier specifier) {
        return specifier == null ? null : specifier.getCode();
    }
}