package com.apimonitor.scheduler;

import com.apimonitor.model.CheckResult;
import com.apimonitor.model.MonitoredEndpoint;
import com.apimonitor.repository.CheckResultRepository;
import com.apimonitor.repository.MonitoredEndpointRepository;
import com.apimonitor.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonitoringScheduler {

    private final MonitoredEndpointRepository endpointRepository;
    private final CheckResultRepository checkResultRepository;
    private final AlertService alertService;
    private final RestTemplate restTemplate;

    /**
     * Runs every 60 seconds.
     * Checks all active endpoints and records results.
     */
    @Scheduled(fixedDelay = 60000)
    public void runChecks() {
        List<MonitoredEndpoint> activeEndpoints = endpointRepository.findAllActive();
        log.info("Running checks for {} endpoints", activeEndpoints.size());

        for (MonitoredEndpoint endpoint : activeEndpoints) {
            if (shouldCheck(endpoint)) {
                checkEndpoint(endpoint);
            }
        }
    }

    /**
     * Decides if enough time has passed since the last check.
     * FREE plan: every 5 minutes | PRO plan: every 1 minute
     */
    private boolean shouldCheck(MonitoredEndpoint endpoint) {
        if (endpoint.getLastCheckedAt() == null) return true;
        LocalDateTime nextCheck = endpoint.getLastCheckedAt()
                .plusMinutes(endpoint.getCheckIntervalMinutes());
        return LocalDateTime.now().isAfter(nextCheck);
    }

    /**
     * Makes the actual HTTP request to the endpoint.
     * Records timing, status code, success or failure.
     */
    private void checkEndpoint(MonitoredEndpoint endpoint) {
        CheckResult result = new CheckResult();
        result.setEndpoint(endpoint);

        long startTime = System.currentTimeMillis();

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    endpoint.getUrl(), String.class);

            long responseTime = System.currentTimeMillis() - startTime;
            int statusCode = response.getStatusCode().value();

            // 2xx status = success
            boolean isSuccess = statusCode >= 200 && statusCode < 300;

            result.setSuccess(isSuccess);
            result.setStatusCode(statusCode);
            result.setResponseTimeMs(responseTime);

            updateEndpointStatus(endpoint, isSuccess, null);
            log.info("Checked [{}] {} → {} in {}ms",
                    endpoint.getName(), endpoint.getUrl(), statusCode, responseTime);

        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            result.setSuccess(false);
            result.setResponseTimeMs(responseTime);
            result.setErrorMessage(e.getMessage());

            updateEndpointStatus(endpoint, false, e.getMessage());
            log.warn("Check FAILED [{}] {} → {}",
                    endpoint.getName(), endpoint.getUrl(), e.getMessage());
        }

        // Save the check result to the database
        checkResultRepository.save(result);
    }

    /**
     * Updates endpoint status and fires alert if it just went DOWN.
     * Only alerts after 3 consecutive failures to avoid false alarms.
     */
    private void updateEndpointStatus(MonitoredEndpoint endpoint, boolean success, String error) {
        String previousStatus = endpoint.getStatus();

        if (success) {
            // Was DOWN before, now UP — send recovery alert
            if ("DOWN".equals(previousStatus)) {
                alertService.sendRecoveryAlert(endpoint);
            }
            endpoint.setStatus("UP");
            endpoint.setConsecutiveFailures(0);
        } else {
            endpoint.setConsecutiveFailures(endpoint.getConsecutiveFailures() + 1);
            endpoint.setStatus("DOWN");

            // Only alert after 3 consecutive failures
            if (endpoint.getConsecutiveFailures() == 3) {
                alertService.sendDownAlert(endpoint, error);
            }
        }

        endpoint.setLastCheckedAt(LocalDateTime.now());
        endpointRepository.save(endpoint);
    }
}
/**

        ---

        **This is the heart of the entire product. Here's how it flows:**
        ```
Every 60 seconds
      ↓
Fetch all active endpoints from DB
      ↓
For each endpoint → is it time to check? (based on interval)
        ↓
Make HTTP GET request using RestTemplate
      ↓
Record result (status code, response time, success/fail)
      ↓
              3 consecutive failures? → Send DOWN email alert
        Was DOWN, now UP? → Send RECOVERY email alert
      ↓
Save result to check_results table

 **/