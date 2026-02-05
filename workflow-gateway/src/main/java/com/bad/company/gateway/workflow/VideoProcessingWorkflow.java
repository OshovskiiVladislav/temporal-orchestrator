package com.bad.company.gateway.workflow;

import com.bad.company.gateway.dto.PipelineState;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface VideoProcessingWorkflow extends StageWorkflow {

    String VIDEO_PROCESSING_WORKFLOW = "VideoProcessingWorkflow";

    @Override
    @WorkflowMethod(name = VIDEO_PROCESSING_WORKFLOW)
    PipelineState execute(PipelineState state);

}