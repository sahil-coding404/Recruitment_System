package com.recruitmentsystem.dto;

import com.recruitmentsystem.model.User;
import com.recruitmentsystem.model.UserType;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String address;
    private UserType userType;
    private String profileHeadline;

    public static UserResponse fromEntity(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setAddress(user.getAddress());
        response.setUserType(user.getUserType());
        response.setProfileHeadline(user.getProfileHeadline());
        return response;
    }
}

