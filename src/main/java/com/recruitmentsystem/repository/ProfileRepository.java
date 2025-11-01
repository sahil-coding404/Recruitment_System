package com.recruitmentsystem.repository;

import com.recruitmentsystem.model.Profile;
import com.recruitmentsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByApplicant(User applicant);
    Optional<Profile> findByApplicantId(Long applicantId);
}

