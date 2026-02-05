package com.bad.company.gateway.controller;

import com.bad.company.gateway.api.dto.WorkflowStartRequest;
import com.bad.company.gateway.service.WorkflowInspectorService;
import com.bad.company.gateway.service.WorkflowLauncherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import com.bad.company.gateway.WorkflowApi;
import com.bad.company.gateway.api.dto.WorkflowResultResponse;

@Slf4j
@RestController
@RequiredArgsConstructor
public class WorkflowController implements WorkflowApi {

    private final WorkflowLauncherService workflowLauncherService;
    private final WorkflowInspectorService workflowInspectorService;

    @Override
    public ResponseEntity<WorkflowResultResponse> getWorkflowResult(String workflowId) {
        return ResponseEntity.ok(workflowInspectorService.getWorkflowResult(workflowId));
    }

    @Override
    public ResponseEntity<Void> workflowStart(WorkflowStartRequest workflowStartRequest) {
        workflowLauncherService.startWorkflow(workflowStartRequest);
        return ResponseEntity.accepted().build();
    }

}
