package edu.epam.rd.autotasks.workload_service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionIdFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private TransactionIdFilter filter;

    @Test
    void doFilterInternal_WithHeader() throws ServletException, IOException {
        String transactionId = "test-tx-id";
        when(request.getHeader("X-Transaction-Id")).thenReturn(transactionId);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader("X-Transaction-Id", transactionId);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_WithoutHeader() throws ServletException, IOException {
        when(request.getHeader("X-Transaction-Id")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(org.mockito.ArgumentMatchers.eq("X-Transaction-Id"), org.mockito.ArgumentMatchers.anyString());
        verify(filterChain).doFilter(request, response);
    }
}
