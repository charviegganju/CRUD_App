package com.charvie.jobtracker.application;

import java.util.EnumMap;
import java.util.Map;

import com.charvie.jobtracker.company.Company;
import com.charvie.jobtracker.company.CompanyRepository;
import com.charvie.jobtracker.error.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class JobApplicationService {

    private final JobApplicationRepository applications;
    private final CompanyRepository companies;

    public JobApplicationService(JobApplicationRepository applications, CompanyRepository companies) {
        this.applications = applications;
        this.companies = companies;
    }

    public Page<JobApplicationResponse> find(ApplicationStatus status, Pageable pageable) {
        Page<JobApplication> page = status == null
                ? applications.findAll(pageable)
                : applications.findByStatus(status, pageable);
        return page.map(JobApplicationResponse::from);
    }

    public JobApplicationResponse findById(Long id) {
        return JobApplicationResponse.from(load(id));
    }

    /** Number of applications in each status; statuses with none are reported as 0. */
    public Map<ApplicationStatus, Long> summary() {
        Map<ApplicationStatus, Long> totals = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            totals.put(status, 0L);
        }
        applications.countByStatus().forEach(row -> totals.put(row.status(), row.total()));
        return totals;
    }

    @Transactional
    public JobApplicationResponse create(JobApplicationRequest request) {
        JobApplication application = new JobApplication(
                loadCompany(request.companyId()),
                request.roleTitle().trim(),
                request.appliedOn(),
                request.notes());
        return JobApplicationResponse.from(applications.save(application));
    }

    @Transactional
    public JobApplicationResponse update(Long id, JobApplicationRequest request) {
        JobApplication application = load(id);
        application.update(
                loadCompany(request.companyId()),
                request.roleTitle().trim(),
                request.appliedOn(),
                request.notes());
        return JobApplicationResponse.from(application);
    }

    @Transactional
    public JobApplicationResponse changeStatus(Long id, ApplicationStatus next) {
        JobApplication application = load(id);
        application.moveTo(next);
        return JobApplicationResponse.from(application);
    }

    @Transactional
    public void delete(Long id) {
        applications.delete(load(id));
    }

    private JobApplication load(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new NotFoundException("Application " + id + " not found"));
    }

    private Company loadCompany(Long id) {
        return companies.findById(id)
                .orElseThrow(() -> new NotFoundException("Company " + id + " not found"));
    }
}
