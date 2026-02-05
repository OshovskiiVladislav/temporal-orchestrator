package com.bad.company.gateway.service;

import com.bad.company.gateway.entity.WorkflowConfig;

public interface WorkflowDefinitionService {

    WorkflowConfig getConfigByCode(String workflowCode);

}

