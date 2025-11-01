package com.recruitmentsystem.service;

import com.recruitmentsystem.dto.CreateJobRequest;
import com.recruitmentsystem.model.Job;
import com.recruitmentsystem.model.JobApplication;
import com.recruitmentsystem.model.User;
import com.recruitmentsystem.repository.JobApplicationRepository;
import com.recruitmentsystem.repository.JobRepository;
import com.recruitmentsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Transactional
    public Job createJob(CreateJobRequest request, Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!admin.getUserType().toString().equals("Admin")) {
            throw new RuntimeException("Only admins can create jobs");
        }

        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setCompanyName(request.getCompanyName());
        job.setPostedBy(admin);
        job.setTotalApplications(0);

        return jobRepository.save(job);
    }

    public Job getJobById(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public Job getJobWithApplicants(Long jobId) {
        Job job = getJobById(jobId);
        // Load applications eagerly
        List<JobApplication> applications = jobApplicationRepository.findByJobId(jobId);
        job.setApplications(applications);
        return job;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Transactional
    public String applyForJob(Long jobId, Long applicantId) {
        Job job = getJobById(jobId);
        
        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!applicant.getUserType().toString().equals("Applicant")) {
            throw new RuntimeException("Only applicants can apply for jobs");
        }

        // Check if already applied
        if (jobApplicationRepository.existsByJobIdAndApplicantId(jobId, applicantId)) {
            throw new RuntimeException("You have already applied for this job");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        jobApplicationRepository.save(application);

        // Update total applications count
        job.setTotalApplications(job.getTotalApplications() + 1);
        jobRepository.save(job);

        return "Application submitted successfully";
    }

    public List<User> getAllApplicants() {
        return userRepository.findAll().stream()
                .filter(user -> user.getUserType().toString().equals("Applicant"))
                .collect(Collectors.toList());
    }
}

