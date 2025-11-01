package com.recruitmentsystem.repository;

import com.recruitmentsystem.model.Job;
import com.recruitmentsystem.model.JobApplication;
import com.recruitmentsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByJobId(Long jobId);
    List<JobApplication> findByApplicantId(Long applicantId);
    Optional<JobApplication> findByJobAndApplicant(Job job, User applicant);
    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);
}

