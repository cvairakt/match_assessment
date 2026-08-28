package com.accepted.assessment.repository;

import com.accepted.assessment.entity.MatchOdds;
import com.accepted.assessment.entity.Specifier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchOddsRepository extends JpaRepository<MatchOdds, Long> {

    /**
     * Finds all odds belonging to the given match.
     *
     * @param matchId the id of the {@link com.accepted.assessment.entity.Match}
     * @return the list of odds, ordered by id
     */
    List<MatchOdds> findByMatchIdOrderByIdAsc(Long matchId);

    /**
     * Finds the odd of a given specifier for a match (the natural key guard
     * preventing duplicate specifier rows when creating odds).
     *
     * @param matchId   the id of the match
     * @param specifier the betting outcome
     * @return the matching odds row, if present
     */
    Optional<MatchOdds> findByMatchIdAndSpecifier(Long matchId, Specifier specifier);
}