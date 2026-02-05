package com.bad.company.gateway.entity;

import com.bad.company.gateway.enums.WorkflowIdConflictPolicy;
import com.bad.company.gateway.enums.WorkflowIdReusePolicy;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.util.List;

import java.time.Duration;
import java.util.Map;

@Data
@Document(collection = "workflow_config")
public class WorkflowConfig {

    @Id
    private String id;
    private String workflowName;
    private String workflowId;

    private String workflowCode;

    /**
     * Basic queue and namespace settings
     */
    private String namespace;
    private String taskQueue;

    /**
     * Timeouts
     */
    private Duration workflowExecutionTimeout;
    private Duration workflowRunTimeout;
    private Duration workflowTaskTimeout;
    private Duration startDelay;

    /**
     * Politics
     */
    private WorkflowIdReusePolicy workflowIdReusePolicy;
    private WorkflowIdConflictPolicy workflowIdConflictPolicy;

    /**
     * Scheduler and additional fields
     */
    private String cronSchedule;
    private Map<String, Object> memo;
    private Map<String, Object> searchAttributes;

    /**
     * Flags and metadata
     */
    private boolean disableEagerExecution;
    private String staticSummary;
    private String staticDetails;

    @DocumentReference
    private List<ActivityConfig> activities;

    @DocumentReference
    private List<WorkflowConfig> childWorkflows;

    private RetryConfig retryPolicy;

}
