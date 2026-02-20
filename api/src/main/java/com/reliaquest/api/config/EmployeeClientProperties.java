package com.reliaquest.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "employee.client")
public record EmployeeClientProperties(
        String baseUrl) {}
