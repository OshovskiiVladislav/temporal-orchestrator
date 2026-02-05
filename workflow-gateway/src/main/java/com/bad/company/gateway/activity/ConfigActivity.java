package com.bad.company.gateway.activity;

import com.bad.company.gateway.dto.PipelineStage;
import com.bad.company.gateway.entity.WorkflowConfig;
import io.temporal.activity.ActivityInterface;

import java.util.List;

@ActivityInterface
public interface ConfigActivity {

    WorkflowConfig getWorkflowDefinition(String workflowCode);

    List<PipelineStage> getPipelineStages(String pipelineCode);

}