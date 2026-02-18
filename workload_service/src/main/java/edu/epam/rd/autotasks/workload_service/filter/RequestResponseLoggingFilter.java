package edu.epam.rd.autotasks.workload_service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Slf4j
@Component
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final int MAX_LOG_BODY = 1000; // truncate large bodies
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("\\\"password\\\"\\s*:\\s*\\\".*?\\\"");
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\\"token\\\"\\s*:\\s*\\\".*?\\\"");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();
        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            String method = request.getMethod();
            String uri = request.getRequestURI();
            int status = response.getStatus();

            String requestBody = getSafeBody(requestWrapper.getContentAsByteArray(), request.getContentType());
            String responseBody = getSafeBody(responseWrapper.getContentAsByteArray(), response.getContentType());

            log.info("Transaction: Method={}, URI={}, Status={}, Duration={}ms, Request={}, Response={}",
                    method, uri, status, duration, requestBody, responseBody);

            responseWrapper.copyBodyToResponse();
        }
    }

    private String getSafeBody(byte[] bytes, String contentType) {
        if (bytes == null || bytes.length == 0) return "";
        if (!isTextual(contentType)) return "<skipped: non-text content>";
        String body = new String(bytes, StandardCharsets.UTF_8);
        // Mask sensitive fields
        body = PASSWORD_PATTERN.matcher(body).replaceAll("\"password\":\"***\"");
        body = TOKEN_PATTERN.matcher(body).replaceAll("\"token\":\"***\"");
        if (body.length() > MAX_LOG_BODY) {
            return body.substring(0, MAX_LOG_BODY) + "...<truncated>";
        }
        return body;
    }

    private boolean isTextual(String contentType) {
        if (contentType == null) return false;
        try {
            MediaType mt = MediaType.parseMediaType(contentType);
            return MediaType.APPLICATION_JSON.includes(mt)
                    || MediaType.TEXT_PLAIN.includes(mt)
                    || MediaType.APPLICATION_XML.includes(mt)
                    || MediaType.APPLICATION_FORM_URLENCODED.includes(mt)
                    || (mt.getType().equalsIgnoreCase("text"));
        } catch (Exception e) {
            return false;
        }
    }
}
