package com.recruitmentsystem.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitmentsystem.dto.ResumeParseResponse;
import com.recruitmentsystem.model.Profile;
import com.recruitmentsystem.model.User;
import com.recruitmentsystem.repository.ProfileRepository;
import com.recruitmentsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResumeService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${resume.api.key:ObWeisRWoLj3UdXt3MXMSMWptYFIpQfS}")
    private String resumeApiKey;

    @Value("${resume.upload.dir:uploads/resumes}")
    private String uploadDir;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public ResumeService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.apilayer.com")
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public String uploadAndParseResume(MultipartFile file, Long userId) throws IOException {
        // Validate file type
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || 
            (!originalFilename.toLowerCase().endsWith(".pdf") && 
             !originalFilename.toLowerCase().endsWith(".docx"))) {
            throw new RuntimeException("Only PDF and DOCX files are allowed");
        }

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getUserType().toString().equals("Applicant")) {
            throw new RuntimeException("Only applicants can upload resumes");
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Save file
        String fileName = userId + "_" + System.currentTimeMillis() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Call third-party API to parse resume
        byte[] fileBytes = file.getBytes();
        ResumeParseResponse parseResponse = parseResume(fileBytes);

        // Get or create profile
        Profile profile = profileRepository.findByApplicantId(userId)
                .orElse(new Profile());
        
        if (profile.getApplicant() == null) {
            profile.setApplicant(user);
        }

        // Update profile with parsed data
        profile.setResumeFileAddress(filePath.toString());
        profile.setName(parseResponse.getName() != null ? parseResponse.getName() : user.getName());
        profile.setEmail(parseResponse.getEmail() != null ? parseResponse.getEmail() : user.getEmail());
        profile.setPhone(parseResponse.getPhone());
        
        // Convert lists to JSON strings as per requirements
        if (parseResponse.getSkills() != null && !parseResponse.getSkills().isEmpty()) {
            profile.setSkills(String.join(", ", parseResponse.getSkills()));
        }
        
        if (parseResponse.getEducation() != null && !parseResponse.getEducation().isEmpty()) {
            profile.setEducation(convertListToJsonString(parseResponse.getEducation()));
        }
        
        if (parseResponse.getExperience() != null && !parseResponse.getExperience().isEmpty()) {
            profile.setExperience(convertListToJsonString(parseResponse.getExperience()));
        }

        profileRepository.save(profile);

        return "Resume uploaded and parsed successfully";
    }

    private ResumeParseResponse parseResume(byte[] fileBytes) {
        try {
            String responseJson = webClient.post()
                    .uri("/resume_parser/upload")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE)
                    .header("apikey", resumeApiKey)
                    .bodyValue(fileBytes)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> {
                        return clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    return Mono.error(new RuntimeException("Resume parsing API error: " + errorBody));
                                });
                    })
                    .bodyToMono(String.class)
                    .block();

            if (responseJson == null || responseJson.trim().isEmpty()) {
                throw new RuntimeException("Empty response from resume parsing API");
            }

            // Parse JSON response
            return objectMapper.readValue(responseJson, ResumeParseResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing resume: " + e.getMessage(), e);
        }
    }

    private String convertListToJsonString(List<Map<String, Object>> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            // Fallback to simple string representation
            return list.stream()
                    .map(map -> map.toString())
                    .collect(Collectors.joining("; "));
        }
    }

    public Profile getApplicantProfile(Long applicantId) {
        return profileRepository.findByApplicantId(applicantId)
                .orElseThrow(() -> new RuntimeException("Profile not found for applicant"));
    }
}

