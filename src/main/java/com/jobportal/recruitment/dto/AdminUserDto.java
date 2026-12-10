package com.jobportal.recruitment.dto;

import com.jobportal.recruitment.entity.Role;

public record AdminUserDto(Long id, String fullName, String email, Role role, boolean enabled) {

}
