package com.charvie.jobtracker.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 120) String location) {
}
