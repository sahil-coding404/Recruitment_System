package com.recruitmentsystem.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum UserType {
    Admin,
    Applicant;

    @JsonCreator
    public static UserType fromString(String value) {
        if (value == null) {
            return null;
        }
        for (UserType type : UserType.values()) {
            if (type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown UserType: " + value + ". Expected: Admin or Applicant");
    }

    @JsonValue
    public String toValue() {
        return this.name();
    }
}

