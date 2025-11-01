package com.recruitmentsystem.service;

import com.recruitmentsystem.dto.AuthResponse;
import com.recruitmentsystem.dto.LoginRequest;
import com.recruitmentsystem.dto.SignupRequest;
import com.recruitmentsystem.model.Profile;
import com.recruitmentsystem.model.User;
import com.recruitmentsystem.repository.ProfileRepository;
import com.recruitmentsystem.repository.UserRepository;
import com.recruitmentsystem.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setUserType(request.getUserType());
        user.setProfileHeadline(request.getProfileHeadline());
        user.setAddress(request.getAddress());

        user = userRepository.save(user);

        // Create profile for applicant users
        if (user.getUserType().toString().equals("Applicant")) {
            Profile profile = new Profile();
            profile.setApplicant(user);
            profileRepository.save(profile);
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getUserType().toString());
        return new AuthResponse(token, "User registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getUserType().toString());
        return new AuthResponse(token, "Login successful");
    }
}

