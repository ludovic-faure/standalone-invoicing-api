package com.faure.invoicing.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

public class OutboundLoggingInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger log = LoggerFactory.getLogger(OutboundLoggingInterceptor.class);

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        long start = System.nanoTime();
        try {
            ClientHttpResponse response = execution.execute(request, body);
            logEnvelope(request, response.getStatusCode().value(), elapsedMs(start));
            return response;
        } catch (IOException ex) {
            logEnvelopeFailure(request, elapsedMs(start), ex);
            throw ex;
        }
    }

    private void logEnvelope(HttpRequest request, int status, long durationMs) {
        log.info("OUTBOUND {} {} -> {} ({} ms)",
                request.getMethod(), request.getURI(), status, durationMs);
    }

    private void logEnvelopeFailure(HttpRequest request, long durationMs, IOException ex) {
        log.warn("OUTBOUND {} {} -> FAILED ({} ms)",
                request.getMethod(), request.getURI(), durationMs, ex);
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
