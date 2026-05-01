package edu.epam.rd.autotasks.gymcrm.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";
    private static final String MDC_TRANSACTION_ID = "transactionId";

    @Override
    public void apply(RequestTemplate template) {
        // Pass JWT Token
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() != null) {
            template.header("Authorization", "Bearer " + authentication.getCredentials().toString());
        }

        // Pass Transaction ID
        String transactionId = MDC.get(MDC_TRANSACTION_ID);
        if (transactionId != null) {
            template.header(TRANSACTION_ID_HEADER, transactionId);
        }
    }
}
