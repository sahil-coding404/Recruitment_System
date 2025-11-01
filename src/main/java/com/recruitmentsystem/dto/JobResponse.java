package com.recruitmentsystem.dto;

import com.recruitmentsystem.model.Job;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime postedOn;
    private Integer totalApplications;
    private String companyName;
    private Long postedById;
    private String postedByName;
    private List<ApplicantInfo> applicants;

    public static JobResponse fromEntity(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setPostedOn(job.getPostedOn());
        response.setTotalApplications(job.getTotalApplications());
        response.setCompanyName(job.getCompanyName());
        response.setPostedById(job.getPostedBy().getId());
        response.setPostedByName(job.getPostedBy().getName());
        
        if (job.getApplications() != null) {
            response.setApplicants(job.getApplications().stream()
                    .map(app -> {
                        ApplicantInfo info = new ApplicantInfo();
                        info.setId(app.getApplicant().getId());
                        info.setName(app.getApplicant().getName());
                        info.setEmail(app.getApplicant().getEmail());
                        info.setAppliedOn(app.getAppliedOn());
                        return info;
                    })
                    .collect(Collectors.toList()));
        } else {
            response.setApplicants(new ArrayList<>());
        }
        
        return response;
    }

    @Data
    public static class ApplicantInfo {
        private Long id;
        private String name;
        private String email;
        private LocalDateTime appliedOn;
    }
}

