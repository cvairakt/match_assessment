package com.accepted.assessment.entity;

import lombok.Getter;

/**
 * The betting outcome a {@link MatchOdds} refers to.
 * Stored in the database via its code; see {@link SpecifierConverter}.
 */
@Getter
public enum Specifier {
    ONE("1"),
    X("X"),
    TWO("2");

    private final String code;

    Specifier(String code) {
        this.code = code;
    }

    /**
     * Resolves a specifier from its code.
     *
     * @param code the betting code, e.g. "X"
     * @return the matching constant, or {@code null} if unknown
     */
    public static Specifier fromCode(String code) {
        for (Specifier specifier : values()) {
            if (specifier.code.equals(code)) {
                return specifier;
            }
        }
        return null;
    }
}