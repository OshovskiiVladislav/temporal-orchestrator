package com.bad.company.gateway.service;

import com.bad.company.gateway.api.dto.WorkflowResultResponse;

public interface WorkflowInspectorService {

    WorkflowResultResponse getWorkflowResult(String workflowId);

}
