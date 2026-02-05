package com.bad.company.gateway.service.impl;

import com.bad.company.gateway.api.dto.WorkflowResultResponse;
import com.bad.company.gateway.service.WorkflowInspectorService;
import io.temporal.api.enums.v1.WorkflowExecutionStatus;
import io.temporal.api.workflowservice.v1.DescribeWorkflowExecutionResponse;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowStub;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowInspectorServiceImpl implements WorkflowInspectorService {

    private final WorkflowClient workflowClient;

    @Override
    public WorkflowResultResponse getWorkflowResult(String workflowId) {
        WorkflowStub stub = workflowClient.newUntypedWorkflowStub(workflowId);

        DescribeWorkflowExecutionResponse description = stub.describe().getRawDescription();
        WorkflowExecutionStatus status = description.getWorkflowExecutionInfo().getStatus();

        WorkflowResultResponse response = new WorkflowResultResponse();
        response.setWorkflowId(workflowId);
        response.setStatus(mapStatus(status));

        if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_COMPLETED) {
            try {
                response.setResultData(stub.getResult(Map.class));
            } catch (Exception e) {
                log.error("Failed to parse result for {}", workflowId, e);
            }
        }
        else if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_FAILED) {
            try {
                stub.getResult(Map.class);
            } catch (Exception e) {
                response.setError(e.getMessage());
            }
        }

        return response;
    }

    private WorkflowResultResponse.StatusEnum mapStatus(WorkflowExecutionStatus status) {
        return switch (status) {
            case WORKFLOW_EXECUTION_STATUS_RUNNING -> WorkflowResultResponse.StatusEnum.RUNNING;
            case WORKFLOW_EXECUTION_STATUS_COMPLETED -> WorkflowResultResponse.StatusEnum.COMPLETED;
            case WORKFLOW_EXECUTION_STATUS_FAILED -> WorkflowResultResponse.StatusEnum.FAILED;
            case WORKFLOW_EXECUTION_STATUS_TERMINATED -> WorkflowResultResponse.StatusEnum.TERMINATED;
            case WORKFLOW_EXECUTION_STATUS_TIMED_OUT -> WorkflowResultResponse.StatusEnum.FAILED;
            default -> WorkflowResultResponse.StatusEnum.UNKNOWN;
        };
    }

}
