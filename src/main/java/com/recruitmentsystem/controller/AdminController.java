package com.recruitmentsystem.controller;

import com.recruitmentsystem.dto.CreateJobRequest;
import com.recruitmentsystem.dto.JobResponse;
import com.recruitmentsystem.dto.ProfileResponse;
import com.recruitmentsystem.dto.UserResponse;
import com.recruitmentsystem.model.Job;
import com.recruitmentsystem.model.Profile;
import com.recruitmentsystem.model.User;
import com.recruitmentsystem.security.UserPrincipal;
import com.recruitmentsystem.service.JobService;
import com.recruitmentsystem.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/job")
    public ResponseEntity<Map<String, Object>> createJob(
            @RequestBody CreateJobRequest request,
            Authentication authentication) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Long adminId = userPrincipal.getUserId();
            Job job = jobService.createJob(request, adminId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", job.getId());
            response.put("title", job.getTitle());
            response.put("description", job.getDescription());
            response.put("companyName", job.getCompanyName());
            response.put("message", "Job created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/job/{job_id}")
    public ResponseEntity<JobResponse> getJobWithApplicants(@PathVariable("job_id") Long jobId) {
        try {
            Job job = jobService.getJobWithApplicants(jobId);
            return ResponseEntity.ok(JobResponse.fromEntity(job));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/applicants")
    public ResponseEntity<List<UserResponse>> getAllApplicants() {
        try {
            List<User> applicants = jobService.getAllApplicants();
            List<UserResponse> response = applicants.stream()
                    .map(UserResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/applicant/{applicant_id}")
    public ResponseEntity<ProfileResponse> getApplicantProfile(@PathVariable("applicant_id") Long applicantId) {
        try {
            Profile profile = resumeService.getApplicantProfile(applicantId);
            return ResponseEntity.ok(ProfileResponse.fromEntity(profile));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}

