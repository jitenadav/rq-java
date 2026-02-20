package com.reliaquest.api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(EmployeeClientProperties.class)
public class ApiConfig {

    @Bean
    RestClient employeeRestClient(RestClient.Builder builder, EmployeeClientProperties properties) {
        return builder.baseUrl(properties.baseUrl()).build();
    }

}
