package com.bad.company.gateway.workflow;


import com.bad.company.gateway.dto.PipelineState;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface GenericDagWorkflow {

    @WorkflowMethod
    PipelineState run(String workflowCode, PipelineState initialState);

}