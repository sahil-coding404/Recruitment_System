package com.recruitmentsystem.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumeParseResponse {
    private String name;
    private String email;
    private String phone;
    private List<Map<String, Object>> education;
    private List<Map<String, Object>> experience;
    private List<String> skills;
}

