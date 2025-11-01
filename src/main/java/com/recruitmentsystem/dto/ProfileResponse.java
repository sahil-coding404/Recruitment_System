package com.recruitmentsystem.dto;

import com.recruitmentsystem.model.Profile;
import lombok.Data;

@Data
public class ProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String skills;
    private String education;
    private String experience;
    private String resumeFileAddress;

    public static ProfileResponse fromEntity(Profile profile) {
        ProfileResponse response = new ProfileResponse();
        response.setId(profile.getId());
        response.setName(profile.getName());
        response.setEmail(profile.getEmail());
        response.setPhone(profile.getPhone());
        response.setSkills(profile.getSkills());
        response.setEducation(profile.getEducation());
        response.setExperience(profile.getExperience());
        response.setResumeFileAddress(profile.getResumeFileAddress());
        return response;
    }
}

