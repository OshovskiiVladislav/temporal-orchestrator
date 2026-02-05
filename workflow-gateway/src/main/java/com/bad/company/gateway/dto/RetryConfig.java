package com.bad.company.gateway.dto;

import lombok.Data;

@Data
public class RetryConfig {

    private int initialIntervalSeconds;
    private double backoffCoefficient;
    private int maximumAttempts;

}