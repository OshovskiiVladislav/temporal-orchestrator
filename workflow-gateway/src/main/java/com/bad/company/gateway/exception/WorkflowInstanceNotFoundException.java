package com.bad.company.gateway.exception;

public class WorkflowInstanceNotFoundException extends RuntimeException {

    public WorkflowInstanceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

}
