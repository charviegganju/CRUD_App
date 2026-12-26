package com.charvie.jobtracker.application;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record JobApplicationRequest(
        @NotNull Long companyId,
        @NotBlank @Size(max = 120) String roleTitle,
        @NotNull @PastOrPresent LocalDate appliedOn,
        @Size(max = 1000) String notes) {
}
