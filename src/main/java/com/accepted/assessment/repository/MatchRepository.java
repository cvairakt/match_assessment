package com.accepted.assessment.repository;

import com.accepted.assessment.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    /**
     * Searches matches by an optional, case-insensitive team filter matching either participating team.
     */
	@Query("""
    select m from Match m
    where (
        cast(:team as string) is null
        or lower(m.teamA) like lower(concat('%', cast(:team as string), '%'))
        or lower(m.teamB) like lower(concat('%', cast(:team as string), '%'))
    )
""")
	List<Match> search(@Param("team") String team);
}