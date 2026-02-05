package com.bad.company.gateway.workflow;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

import com.bad.company.gateway.dto.PipelineState;

@WorkflowInterface
public interface AudioProcessingWorkflow extends StageWorkflow {

    String AUDIO_PROCESSING_WORKFLOW = "AudioProcessingWorkflow";

    @Override
    @WorkflowMethod(name = AUDIO_PROCESSING_WORKFLOW)
    PipelineState execute(PipelineState state);

}