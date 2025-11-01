package com.recruitmentsystem.dto;

import com.recruitmentsystem.model.UserType;
import lombok.Data;

@Data
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private UserType userType;
    private String profileHeadline;
    private String address;
}

