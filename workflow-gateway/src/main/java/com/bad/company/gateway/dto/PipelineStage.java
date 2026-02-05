package com.bad.company.gateway.dto;

import lombok.Data;

import java.util.List;


@Data
public class PipelineStage {

    /**
     * Stage identification
     */
    private String code;

    /**
     * Temporal child workflow type (Which class should I run)
     */
    private String workflowClass;

    /**
     * Queue for this stage
     */
    private String taskQueue;

    /**
     * DAG dependencies (The list of stage codes that must be completed before this)
     */
    private List<String> dependsOn;
}
