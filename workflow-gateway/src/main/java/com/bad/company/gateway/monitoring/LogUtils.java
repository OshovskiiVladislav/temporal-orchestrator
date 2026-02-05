package com.bad.company.gateway.monitoring;

import lombok.experimental.UtilityClass;

@UtilityClass
public class LogUtils {

    public static final String HTTP_LOG_TEMPLATE = "%s [requestId: %s]";
    public static final String HTTP_LOG_TEMPLATE_FULL = "%s [protocol: http, path: %s, requestId: %s]";

    public static final String UNKNOWN = "Unknown";
    public static final String CANNOT_PARSE_RESULT_MSG = "Cannot parse result into JSON";

    public static final String WORKFLOW_STARTING_MSG = "Starting workflow {} for request: \"{}\"";
    public static final String WORKFLOW_RESULT_SUCCESS_MSG = "Result for workflow with id %s: [%s]";
    public static final String WORKFLOW_STARTED_SUCCESSFULLY_MSG = "Workflow 'TYPE--{} with id \"{}\"' and run id \"{}\" started successfully.";

    public static String toHttpLogFull(String message) {
        return HTTP_LOG_TEMPLATE_FULL.formatted(message, HttpContext.getMethodAndPathSafe(), HttpContext.getRequestIdSafe());
    }

    public static String toHttpLog(String message) {
        return HTTP_LOG_TEMPLATE.formatted(message, HttpContext.getRequestIdSafe());
    }

}
