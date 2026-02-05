package com.bad.company.gateway.monitoring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;

import java.util.Optional;
import java.util.UUID;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static com.bad.company.gateway.monitoring.LogUtils.UNKNOWN;

@Slf4j
public record HttpContext(HttpMethod method,
                          String requestId,
                          String query,
                          String path) implements AutoCloseable {

    private static final ThreadLocal<HttpContext> CONTEXT_HOLDER = new ThreadLocal<>();

    private static final String EMPTY = "";
    private static final String QUERY_PREFIX = "?";
    private static final String EMPTY_CONTEXT_LOG = "Http context is empty";
    private static final String FORMAT_METHOD_PATH_QUERY = "%s %s%s";

    public static HttpContext create(HttpMethod method, String path, String query) {
        HttpContext context = new HttpContext(method, getTraceId(), query, path);
        CONTEXT_HOLDER.set(context);
        return context;
    }

    public static Optional<HttpContext> getCurrent() {
        var context = CONTEXT_HOLDER.get();
        if (isNull(context)) {
            log.debug(EMPTY_CONTEXT_LOG);
            return Optional.empty();
        }
        return Optional.of(context);
    }

    public static String getMethodAndPathSafe() {
        return getCurrent()
                .map(HttpContext::formatMethodAndPath)
                .orElse(UNKNOWN);
    }

    public static String getRequestIdSafe() {
        return getCurrent().map(HttpContext::requestId).orElse(UNKNOWN);
    }

    @Override
    public void close() {
        CONTEXT_HOLDER.remove();
    }

    private static String getTraceId() {
        return UUID.randomUUID().toString();
    }

    private static String formatMethodAndPath(HttpContext context) {
        var queryStr = nonNull(context.query) ? QUERY_PREFIX + context.query : EMPTY;
        return FORMAT_METHOD_PATH_QUERY.formatted(context.method, context.path, queryStr);
    }

}
