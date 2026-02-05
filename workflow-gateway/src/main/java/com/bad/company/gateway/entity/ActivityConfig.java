package com.bad.company.gateway.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Duration;

@Data
@Document(collection = "activity_config")
public class ActivityConfig {

    @Id
    private String id;

    /**
     * Identification
     */
    private String code;
    private String activityType;

    /**
     * Basic queue settings
     */
    private String taskQueue;

    /**
     * Timeouts
     */
    private Duration heartbeatTimeout;
    private Duration scheduleToCloseTimeout;
    private Duration scheduleToStartTimeout;
    private Duration startToCloseTimeout;

    /**
     * Retries
     */
    private RetryConfig retryPolicy;

    /**
     * Policies and flags
     */
    private ActivityCancellationType cancellationType;
    private boolean disableEagerExecution;
    private ActivityPriority priority;

    /**
     * Metadata and UI
     */
    private String summary;
}
