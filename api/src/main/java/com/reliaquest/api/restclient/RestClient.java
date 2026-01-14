package com.reliaquest.api.restclient;

import com.reliaquest.api.exception.TooManyRequestsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Configuration
@Slf4j
public class RestClient {

    // We should use WebClient instead of RestTemplate as this is a thread-blocking call
    private final RestTemplate restTemplate = new RestTemplate();

    @Retryable(
            retryFor = { TooManyRequestsException.class },
            maxAttemptsExpression = "${retry.maxAttempts:3}",
            backoff = @Backoff(
                    delayExpression = "${retry.delayExpression:2000}",
                    multiplierExpression = "${retry.multiplier:2}",
                    maxDelayExpression = "${retry.maxDelay:10000}"
            )
    )
    public <REQ, RES>ResponseEntity<RES> request(String url, HttpMethod httpMethod,  HttpEntity<REQ> request, Class<RES> responseType) {
        ResponseEntity<RES> response;
        try {
            log.info("Request to {} endpoint: {}", httpMethod.name(), url);
            response = restTemplate.exchange(url, httpMethod, request, responseType);
            retryForTooManyRequests(response, url);
        }catch (TooManyRequestsException e) {
            log.error("Error while {} request to: {}, retrying", httpMethod.name(), url);
            throw e;
        }
        return response;
    }

    @Recover
    public <REQ, RES>ResponseEntity<RES> recover(TooManyRequestsException e, String url, HttpMethod httpMethod,  HttpEntity<REQ> request, Class<RES> responseType) {
        log.error("Retries exhausted for url {}:{} with exception", httpMethod.name(), url, e);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(null);
    }

    private <RES> void retryForTooManyRequests(ResponseEntity<RES> response, String url) {
        if(Objects.nonNull(response) && HttpStatus.TOO_MANY_REQUESTS.equals(response.getStatusCode())) {
            log.info("Too many requests received at endpoint {}", url);
            throw new TooManyRequestsException("Too many requests");
        }
    }
}
