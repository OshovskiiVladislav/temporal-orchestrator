package com.bad.company.gateway.service.impl;

import com.bad.company.gateway.entity.WorkflowConfig;
import com.bad.company.gateway.repository.WorkflowConfigRepository;
import com.bad.company.gateway.service.WorkflowDefinitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class WorkflowDefinitionServiceImpl implements WorkflowDefinitionService {

    private final WorkflowConfigRepository repository;

    @Override
    public WorkflowConfig getConfigByCode(String workflowCode) {
        return repository.findByWorkflowCode(workflowCode)
                .orElseThrow(() -> new NoSuchElementException("Workflow config not found: " + workflowCode));
    }

}
