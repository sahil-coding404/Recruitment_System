package com.recruitmentsystem.dto;

import lombok.Data;

@Data
public class CreateJobRequest {
    private String title;
    private String description;
    private String companyName;
}

