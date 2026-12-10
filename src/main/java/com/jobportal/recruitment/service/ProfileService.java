package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.ProfileRequestDto;
import com.jobportal.recruitment.dto.ProfileResponseDto;
import com.jobportal.recruitment.entity.JobSeekerProfile;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.JobSeekerProfileRepository;
import com.jobportal.recruitment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ProfileService {

    public record CvFile(Resource resource, String originalName) {}

    private final JobSeekerProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final Path uploadDir;

    public ProfileService(JobSeekerProfileRepository profileRepository,
                          UserRepository userRepository,
                          @Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    @Transactional
    public ProfileResponseDto save(String email, ProfileRequestDto request) {
        JobSeekerProfile profile = profileRepository.findByUserEmail(email).orElseGet(() -> {
            JobSeekerProfile p = new JobSeekerProfile();
            p.setUser(userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
            return p;
        });
        profile.setPhone(request.getPhone());
        profile.setHeadline(request.getHeadline());
        profile.setSummary(request.getSummary());
        profile.setSkills(request.getSkills());
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfileResponseDto getMine(String email) {
        return toResponse(findProfile(email));
    }

    @Transactional
    public ProfileResponseDto uploadCv(String email, MultipartFile file) throws IOException {
        JobSeekerProfile profile = findProfile(email);
        validatePdf(file);

        String storedName = UUID.randomUUID() + ".pdf";
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, uploadDir.resolve(storedName));
        }

        String oldName = profile.getCvFileName();
        profile.setCvFileName(storedName);
        String original = StringUtils.getFilename(file.getOriginalFilename());
        profile.setCvOriginalName(original != null ? original : "cv.pdf");

        if (oldName != null) {
            Files.deleteIfExists(uploadDir.resolve(oldName)); // replace, don't pile up old CVs
        }
        return toResponse(profile); // managed entity: changes are saved at commit
    }

    @Transactional(readOnly = true)
    public CvFile loadCv(String email) {
        JobSeekerProfile profile = findProfile(email);
        if (profile.getCvFileName() == null) {
            throw new ResourceNotFoundException("No CV uploaded yet");
        }
        Resource resource = new FileSystemResource(uploadDir.resolve(profile.getCvFileName()));
        if (!resource.exists()) {
            throw new ResourceNotFoundException("CV file is missing on the server");
        }
        return new CvFile(resource, profile.getCvOriginalName());
    }

    private JobSeekerProfile findProfile(String email) {
        return profileRepository.findByUserEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Create your profile first"));
    }

    private void validatePdf(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a file");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            if (head.length < 4 || !"%PDF".equals(new String(head, StandardCharsets.US_ASCII))) {
                throw new IllegalArgumentException("File is not a valid PDF");
            }
        }
    }

    private ProfileResponseDto toResponse(JobSeekerProfile p) {
        return new ProfileResponseDto(p.getId(), p.getUser().getFullName(), p.getUser().getEmail(),
            p.getPhone(), p.getHeadline(), p.getSummary(), p.getSkills(),
            p.getCvFileName() != null, p.getCvOriginalName());
    }
}