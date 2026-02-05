package com.bad.company.gateway.entity;

import lombok.Data;

import java.time.Duration;
import java.util.List;

@Data
public class RetryConfig {

    /**
     * Intervals and coefficients
     */
    private Duration initialInterval;
    private Duration maximumInterval;
    private double backoffCoefficient;

    /**
     * Constraints
     */
    private int maximumAttempts;

    /**
     * Error handling
     */
    private List<String> doNotRetry;

}