package com.charvie.jobtracker.application;

import java.time.LocalDate;

import com.charvie.jobtracker.company.Company;
import com.charvie.jobtracker.error.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 120)
    private String roleTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(nullable = false)
    private LocalDate appliedOn;

    @Column(length = 1000)
    private String notes;

    protected JobApplication() {
        // required by JPA
    }

    public JobApplication(Company company, String roleTitle, LocalDate appliedOn, String notes) {
        this.company = company;
        this.roleTitle = roleTitle;
        this.appliedOn = appliedOn;
        this.notes = notes;
    }

    public void update(Company company, String roleTitle, LocalDate appliedOn, String notes) {
        this.company = company;
        this.roleTitle = roleTitle;
        this.appliedOn = appliedOn;
        this.notes = notes;
    }

    /** The only way to change the status, so the rules cannot be skipped. */
    public void moveTo(ApplicationStatus next) {
        if (!status.canMoveTo(next)) {
            throw new ConflictException("Cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public Long getId() {
        return id;
    }

    public Company getCompany() {
        return company;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDate getAppliedOn() {
        return appliedOn;
    }

    public String getNotes() {
        return notes;
    }
}
