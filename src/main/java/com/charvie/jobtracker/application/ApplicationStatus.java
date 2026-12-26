package com.charvie.jobtracker.application;

import java.util.Set;

/** Stages of a job application, and which stage may follow which. */
public enum ApplicationStatus {
    APPLIED,
    INTERVIEW,
    OFFER,
    REJECTED,
    WITHDRAWN;

    public boolean canMoveTo(ApplicationStatus next) {
        return allowedNext().contains(next);
    }

    private Set<ApplicationStatus> allowedNext() {
        return switch (this) {
            case APPLIED -> Set.of(INTERVIEW, REJECTED, WITHDRAWN);
            case INTERVIEW -> Set.of(OFFER, REJECTED, WITHDRAWN);
            case OFFER -> Set.of(WITHDRAWN);
            case REJECTED, WITHDRAWN -> Set.of();
        };
    }
}
