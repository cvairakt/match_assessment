package com.accepted.assessment.entity;

import lombok.Getter;

@Getter
public enum Sport {
    FOOTBALL("1"),
    BASKETBALL("2");

    private final String code;

    Sport(String code) {
        this.code = code;
    }

    /**
     * Resolves a sport from its code.
     *
     * @param code the sport code, e.g. "1"
     * @return the matching constant, or {@code null} if unknown
     */
    public static Sport fromCode(String code) {
        for (Sport sport : values()) {
            if (sport.code.equals(code)) {
                return sport;
            }
        }
        return null;
    }
}