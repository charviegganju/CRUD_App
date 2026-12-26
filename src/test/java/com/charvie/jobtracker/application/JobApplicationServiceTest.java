package com.charvie.jobtracker.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.charvie.jobtracker.company.Company;
import com.charvie.jobtracker.company.CompanyRepository;
import com.charvie.jobtracker.error.ConflictException;
import com.charvie.jobtracker.error.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository applications;

    @Mock
    private CompanyRepository companies;

    @InjectMocks
    private JobApplicationService service;

    @Test
    void createFailsWhenCompanyDoesNotExist() {
        when(companies.findById(9L)).thenReturn(Optional.empty());
        JobApplicationRequest request =
                new JobApplicationRequest(9L, "Java Developer", LocalDate.of(2026, 1, 5), null);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(NotFoundException.class);
        verify(applications, never()).save(any());
    }

    @Test
    void illegalStatusChangeLeavesStatusUntouched() {
        JobApplication application = new JobApplication(
                new Company("Acme", "Pune"), "Java Developer", LocalDate.of(2026, 1, 5), null);
        when(applications.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> service.changeStatus(1L, ApplicationStatus.OFFER))
                .isInstanceOf(ConflictException.class);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
    }

    @Test
    void summaryIncludesStatusesWithNoApplications() {
        when(applications.countByStatus()).thenReturn(List.of(new StatusCount(ApplicationStatus.APPLIED, 3)));

        assertThat(service.summary())
                .hasSize(ApplicationStatus.values().length)
                .containsEntry(ApplicationStatus.APPLIED, 3L)
                .containsEntry(ApplicationStatus.OFFER, 0L);
    }
}
