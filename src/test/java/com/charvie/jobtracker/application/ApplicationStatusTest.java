package com.charvie.jobtracker.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ApplicationStatusTest {

    @ParameterizedTest
    @CsvSource({"APPLIED,INTERVIEW", "APPLIED,REJECTED", "INTERVIEW,OFFER", "OFFER,WITHDRAWN"})
    void allowsForwardMoves(ApplicationStatus from, ApplicationStatus to) {
        assertThat(from.canMoveTo(to)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(ApplicationStatus.class)
    void rejectedIsFinal(ApplicationStatus next) {
        assertThat(ApplicationStatus.REJECTED.canMoveTo(next)).isFalse();
    }

    @Test
    void cannotSkipTheInterview() {
        assertThat(ApplicationStatus.APPLIED.canMoveTo(ApplicationStatus.OFFER)).isFalse();
    }
}
