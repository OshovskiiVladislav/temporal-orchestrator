package com.bad.company.gateway.enums;

public enum WorkflowIdReusePolicy {

    ALLOW_DUPLICATE,
    ALLOW_DUPLICATE_FAILED_ONLY,
    REJECT_DUPLICATE,
    TERMINATE_IF_RUNNING

}
