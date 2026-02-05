package com.bad.company.gateway.service.impl;

import com.bad.company.gateway.activity.ConfigActivity;
import com.bad.company.gateway.dto.PipelineStage;
import com.bad.company.gateway.entity.WorkflowConfig;
import com.bad.company.gateway.service.PipelineConfigService;
import com.bad.company.gateway.service.WorkflowDefinitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowConfigServiceImpl implements ConfigActivity {

    private final WorkflowDefinitionService workflowService;
    private final PipelineConfigService pipelineService;

    @Override
    public WorkflowConfig getWorkflowDefinition(String workflowCode) {
        log.info("Activity: Loading technical config for {}", workflowCode);
        return workflowService.getConfigByCode(workflowCode);
    }

    @Override
    public List<PipelineStage> getPipelineStages(String pipelineCode) {
        log.info("Activity: Fetching DAG stages for pipeline {}", pipelineCode);
        return pipelineService.getStagesByCode(pipelineCode);
    }

}
