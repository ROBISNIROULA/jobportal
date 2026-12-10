package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.LoginRequestDto;
import com.jobportal.recruitment.dto.LoginResponseDto;
import com.jobportal.recruitment.dto.RegisterRequestDto;
import com.jobportal.recruitment.entity.Role;
import com.jobportal.recruitment.entity.User;
import com.jobportal.recruitment.repository.UserRepository;
import com.jobportal.recruitment.security.JwtUtil;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public User register(RegisterRequestDto request) {
        if (request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Public registration cannot create ADMIN accounts");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        return userRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (!user.isEnabled()) {
            throw new AccessDeniedException("This account has been disabled");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new LoginResponseDto(token, user.getEmail(), user.getRole().name());
    }
}