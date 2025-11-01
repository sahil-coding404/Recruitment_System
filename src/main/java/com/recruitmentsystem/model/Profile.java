package com.recruitmentsystem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false, unique = true)
    private User applicant;

    @Column(nullable = true)
    private String resumeFileAddress;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String skills;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String education;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String experience;

    @Column(nullable = true)
    private String name;

    @Column(nullable = true)
    private String email;

    @Column(nullable = true)
    private String phone;
}

