package com.accepted.assessment.config;

import com.accepted.assessment.entity.Match;
import com.accepted.assessment.entity.MatchOdds;
import com.accepted.assessment.entity.Specifier;
import com.accepted.assessment.entity.Sport;
import com.accepted.assessment.repository.MatchRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Seeds the database with sample data on first startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final MatchRepository matchRepository;
    private final boolean enabled;

    public DataSeeder(MatchRepository matchRepository,
                      @Value("${app.seed.enabled:true}") boolean enabled) {
        this.matchRepository = matchRepository;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || matchRepository.count() > 0) {
            return;
        }

        Match match = new Match();
        match.setDescription("OSFP-PAO");
        match.setMatchDate(LocalDate.of(2026, 8, 30));
        match.setMatchTime(LocalTime.of(12, 0));
        match.setTeamA("OSFP");
        match.setTeamB("PAO");
        match.setSport(Sport.FOOTBALL);

        match.addOdds(odds(Specifier.ONE, "1.85"));
        match.addOdds(odds(Specifier.X, "3.40"));
        match.addOdds(odds(Specifier.TWO, "4.20"));

        matchRepository.save(match);
    }

    private MatchOdds odds(Specifier specifier, String odd) {
        MatchOdds odds = new MatchOdds();
        odds.setSpecifier(specifier);
        odds.setOdd(new BigDecimal(odd));
        return odds;
    }
}