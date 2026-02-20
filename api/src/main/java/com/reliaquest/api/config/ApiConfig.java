package com.reliaquest.api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialRandomBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Configuration
@EnableConfigurationProperties(EmployeeClientProperties.class)
public class ApiConfig {

    @Bean
    RestClient employeeRestClient(RestClient.Builder builder, EmployeeClientProperties properties) {
        return builder.baseUrl(properties.baseUrl()).build();
    }

    @Bean
    RetryTemplate employeeRetryTemplate(EmployeeClientProperties properties) {
        RetryTemplate retryTemplate = new RetryTemplate();

        retryTemplate.setRetryPolicy(new SimpleRetryPolicy(
                Math.max(properties.maxAttempts(), 1),
                Map.of(HttpClientErrorException.TooManyRequests.class, true),
                true));

        ExponentialRandomBackOffPolicy backOffPolicy = new ExponentialRandomBackOffPolicy();
        backOffPolicy.setInitialInterval(Math.max(properties.initialRetryDelayMs(), 1L));
        backOffPolicy.setMaxInterval(Math.max(properties.maxRetryDelayMs(), 1L));
        backOffPolicy.setMultiplier(Math.max(properties.retryMultiplier(), 1.0));
        retryTemplate.setBackOffPolicy(backOffPolicy);

        return retryTemplate;
    }

}
