package com.jobportal.recruitment.dto;

import jakarta.validation.constraints.NotNull;

public record EnabledRequestDto(@NotNull(message = "enabled is required") Boolean enabled) {

}
