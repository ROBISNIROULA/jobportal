package com.jobportal.recruitment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobportal.recruitment.dto.LoginRequestDto;
import com.jobportal.recruitment.dto.LoginResponseDto;
import com.jobportal.recruitment.dto.RegisterRequestDto;
import com.jobportal.recruitment.dto.UserResponseDto;
import com.jobportal.recruitment.entity.User;
import com.jobportal.recruitment.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private final AuthService authService;
	
	public AuthController(AuthService authService) {
		this.authService = authService;
	}
	
	@PostMapping("/register")
	public  ResponseEntity<User> register(@Valid @RequestBody RegisterRequestDto request){
		User savedUser = authService.register(request);
		UserResponseDto response = new UserResponseDto(
			savedUser.getId(), savedUser.getFullName(), savedUser.getEmail(), savedUser.getRole()	
				);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
	}
	
	@PostMapping("/login")
	public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request){
		return ResponseEntity.ok(authService.login(request));
	}

}
