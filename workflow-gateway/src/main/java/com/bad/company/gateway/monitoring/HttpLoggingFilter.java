package com.bad.company.gateway.monitoring;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static java.util.Objects.nonNull;
import static com.bad.company.gateway.monitoring.LogUtils.UNKNOWN;

@Slf4j
@Component
@RequiredArgsConstructor
public class HttpLoggingFilter implements Filter {

    private static final String API_V_1_PATH = "/api/v1";
    private static final String ERROR_INITIALIZE_HTTP_CONTEXT_MSG = "Error while initialize HTTP context";

    private static final String START_HANDLING_MSG = "Start handling request. Body: %s";
    private static final String STOP_HANDLING_MSG = "Stop handling request. Response: %s, Code: %s, ExecTime: %s";

    private static final String START_GET_REQUEST_MSG = "Start GET request";
    private static final String STOP_GET_REQUEST_MSG = "Stop GET request. ExecTime: %s";

    private static final String ERROR_READ_HTTP_REQUEST_BODY_MSG = "Error while read HTTP request body";
    private static final String ERROR_READ_HTTP_RESPONSE_BODY_MSG = "Error while read HTTP response body";
    private static final String ERROR_CREATE_CACHED_HTTP_REQUEST_WHEN_REQUEST = "Error while create CachedHttpRequest, unable to read HTTP request body";
    private static final String ERROR_CREATE_CONTENT_CACHING_WRAPPER_WHEN_RESPONSE = "Error while create ContentCachingResponseWrapper, unable to read HTTP response body";

    private static final Set<HttpMethod> MODIFYING_METHODS = Set.of(
            HttpMethod.POST,
            HttpMethod.PUT,
            HttpMethod.DELETE,
            HttpMethod.PATCH
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpContextData contextData = extractHttpContextData(request);

        try (HttpContext context = HttpContext.create(contextData.method(),
                contextData.path(),
                contextData.query())) {
            handleHttpMethods(request, response, chain, contextData);
        }
    }

    private void handleHttpMethods(ServletRequest request, ServletResponse response, FilterChain chain, HttpContextData contextData) throws IOException, ServletException {
        if (isModifyingMethod(contextData.method())) {
            handleModifyingRequest(request, response, chain);
        } else {
            handleNonModifyingRequest(request, response, chain, contextData.path());
        }
    }

    private HttpContextData extractHttpContextData(ServletRequest request) {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            return new HttpContextData(
                    getMethod(httpRequest),
                    getPath(httpRequest),
                    httpRequest.getQueryString()
            );
        } catch (Exception e) {
            log.warn(ERROR_INITIALIZE_HTTP_CONTEXT_MSG, e);
            return new HttpContextData(null, null, null);
        }
    }

    private void handleModifyingRequest(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        long start = System.currentTimeMillis();
        var cachedRequest = getCachingWrapperIfPossible(request);
        var requestBody = getRequestBody(cachedRequest);
        log.info(LogUtils.toHttpLogFull(START_HANDLING_MSG.formatted(requestBody)));

        var cachedResponse = getCachingWrapperIfPossible(response);
        chain.doFilter(cachedRequest, cachedResponse);

        var responseBody = getResponseBody(cachedResponse);
        var responseStatus = getResponseStatus(cachedResponse);
        var execTime = System.currentTimeMillis() - start;
        log.info(LogUtils.toHttpLog(STOP_HANDLING_MSG.formatted(responseBody, responseStatus, execTime)));
    }

    private void handleNonModifyingRequest(ServletRequest request, ServletResponse response,
                                           FilterChain chain, String path) throws IOException, ServletException {

        if (isApiV1Path(path)) {
            long start = System.currentTimeMillis();
            log.debug(LogUtils.toHttpLogFull(START_GET_REQUEST_MSG));

            chain.doFilter(request, response);

            long execTime = System.currentTimeMillis() - start;
            log.debug(LogUtils.toHttpLog(STOP_GET_REQUEST_MSG.formatted(execTime)));
        } else {
            chain.doFilter(request, response);
        }
    }

    private boolean isModifyingMethod(HttpMethod method) {
        return MODIFYING_METHODS.contains(method);
    }

    private boolean isApiV1Path(String path) {
        return nonNull(path) && path.startsWith(API_V_1_PATH);
    }

    private HttpMethod getMethod(HttpServletRequest request) {
        return HttpMethod.valueOf(request.getMethod());
    }

    private String getPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    private String getRequestBody(ServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper cachedRequest) {
            try {
                return new String(cachedRequest.getContentAsByteArray(), StandardCharsets.UTF_8);
            } catch (Exception e) {
                log.warn(LogUtils.toHttpLog(ERROR_READ_HTTP_REQUEST_BODY_MSG), e);
            }
        }
        return UNKNOWN;
    }

    private String getResponseBody(ServletResponse response) {
        if (response instanceof ContentCachingResponseWrapper cachedResponse) {
            try {
                byte[] responseBytes = cachedResponse.getContentAsByteArray();
                String responseStr = new String(responseBytes, cachedResponse.getCharacterEncoding());
                cachedResponse.copyBodyToResponse();
                return responseStr;
            } catch (Exception e) {
                log.warn(LogUtils.toHttpLog(ERROR_READ_HTTP_RESPONSE_BODY_MSG), e);
            }
        }
        return UNKNOWN;
    }

    private String getResponseStatus(ServletResponse response) {
        if (response instanceof HttpServletResponse httpResponse) {
            return Integer.toString(httpResponse.getStatus());
        }
        return UNKNOWN;
    }

    private ServletRequest getCachingWrapperIfPossible(ServletRequest request) {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            return new ContentCachingRequestWrapper(httpRequest);
        } catch (Exception e) {
            String message = LogUtils.toHttpLog(ERROR_CREATE_CACHED_HTTP_REQUEST_WHEN_REQUEST);
            log.warn(message, e);
            return request;
        }
    }

    private ServletResponse getCachingWrapperIfPossible(ServletResponse response) {
        try {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            return new ContentCachingResponseWrapper(httpResponse);
        } catch (Exception e) {
            String message = LogUtils.toHttpLog(ERROR_CREATE_CONTENT_CACHING_WRAPPER_WHEN_RESPONSE);
            log.warn(message, e);
            return response;
        }
    }

    private record HttpContextData(HttpMethod method, String path, String query) {}

}
