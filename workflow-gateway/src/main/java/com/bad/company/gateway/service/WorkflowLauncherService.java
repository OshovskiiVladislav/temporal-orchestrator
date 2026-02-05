package com.bad.company.gateway.service;

import com.bad.company.gateway.api.dto.WorkflowStartRequest;

public interface WorkflowLauncherService {

    String startWorkflow(WorkflowStartRequest workflowStartRequest);

}
