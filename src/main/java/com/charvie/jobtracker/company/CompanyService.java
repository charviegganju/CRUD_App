package com.charvie.jobtracker.company;

import java.util.List;

import com.charvie.jobtracker.application.JobApplicationRepository;
import com.charvie.jobtracker.error.ConflictException;
import com.charvie.jobtracker.error.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository companies;
    private final JobApplicationRepository applications;

    public CompanyService(CompanyRepository companies, JobApplicationRepository applications) {
        this.companies = companies;
        this.applications = applications;
    }

    public List<CompanyResponse> findAll() {
        return companies.findAll(Sort.by("name")).stream().map(CompanyResponse::from).toList();
    }

    public CompanyResponse findById(Long id) {
        return CompanyResponse.from(load(id));
    }

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        String name = request.name().trim();
        checkNameIsFree(name, null);
        return CompanyResponse.from(companies.save(new Company(name, request.location())));
    }

    @Transactional
    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = load(id);
        String name = request.name().trim();
        checkNameIsFree(name, id);
        company.update(name, request.location());
        return CompanyResponse.from(company);
    }

    @Transactional
    public void delete(Long id) {
        Company company = load(id);
        if (applications.existsByCompanyId(id)) {
            throw new ConflictException("Company " + id + " still has applications");
        }
        companies.delete(company);
    }

    private Company load(Long id) {
        return companies.findById(id)
                .orElseThrow(() -> new NotFoundException("Company " + id + " not found"));
    }

    private void checkNameIsFree(String name, Long ownId) {
        companies.findByNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new ConflictException("Company '" + name + "' already exists");
                });
    }
}
