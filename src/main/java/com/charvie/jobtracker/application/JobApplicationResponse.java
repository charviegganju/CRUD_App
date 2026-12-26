package com.charvie.jobtracker.application;

import java.time.LocalDate;

public record JobApplicationResponse(
        Long id,
        Long companyId,
        String companyName,
        String roleTitle,
        ApplicationStatus status,
        LocalDate appliedOn,
        String notes) {

    public static JobApplicationResponse from(JobApplication application) {
        return new JobApplicationResponse(
                application.getId(),
                application.getCompany().getId(),
                application.getCompany().getName(),
                application.getRoleTitle(),
                application.getStatus(),
                application.getAppliedOn(),
                application.getNotes());
    }
}
