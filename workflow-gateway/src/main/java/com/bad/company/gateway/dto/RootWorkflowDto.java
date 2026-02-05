package com.bad.company.gateway.dto;

import io.temporal.common.RetryOptions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RootWorkflowDto {

    private String workflowName;
    private String taskQueue;
    private RetryOptions retryOptions;

}
