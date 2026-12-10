package com.jobportal.recruitment.dto;

import java.util.Map;

public record StatsDto(long totalUsers, long jobSeekers, long employers, long companies,
                       long jobs, long applications, Map<String, Long> applicationsByStatus) {}