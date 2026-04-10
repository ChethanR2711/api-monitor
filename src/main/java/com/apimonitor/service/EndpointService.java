package com.apimonitor.service;

import com.apimonitor.dto.EndpointRequest;
import com.apimonitor.dto.EndpointStatsResponse;
import com.apimonitor.model.MonitoredEndpoint;
import com.apimonitor.model.User;
import com.apimonitor.repository.CheckResultRepository;
import com.apimonitor.repository.MonitoredEndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EndpointService {

    private final MonitoredEndpointRepository endpointRepository;
    private final CheckResultRepository checkResultRepository;

    // Free plan max 3 endpoints
    private static final int FREE_PLAN_LIMIT = 3;

    public MonitoredEndpoint addEndpoint(User user, EndpointRequest request) {
        // Enforce free plan limit
        if ("FREE".equals(user.getPlan())) {
            long count = endpointRepository.countByUserId(user.getId());
            if (count >= FREE_PLAN_LIMIT) {
                throw new RuntimeException("Free plan allows up to "
                        + FREE_PLAN_LIMIT
                        + " endpoints. Upgrade to Pro for unlimited.");
            }
        }

        MonitoredEndpoint endpoint = new MonitoredEndpoint();
        endpoint.setUser(user);
        endpoint.setName(request.getName());
        endpoint.setUrl(request.getUrl());
        endpoint.setMethod(request.getMethod() != null ? request.getMethod() : "GET");

        // Pro users get 1 min checks, free users get 5 min checks
        endpoint.setCheckIntervalMinutes("PRO".equals(user.getPlan()) ? 1 : 5);

        return endpointRepository.save(endpoint);
    }

    public List<MonitoredEndpoint> getUserEndpoints(Long userId) {
        return endpointRepository.findByUserId(userId);
    }

    public void deleteEndpoint(Long endpointId, Long userId) {
        MonitoredEndpoint endpoint = endpointRepository.findById(endpointId)
                .orElseThrow(() -> new RuntimeException("Endpoint not found"));

        // Make sure users can only delete their own endpoints
        if (!endpoint.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        endpointRepository.delete(endpoint);
    }

    public EndpointStatsResponse getStats(Long endpointId, Long userId) {
        MonitoredEndpoint endpoint = endpointRepository.findById(endpointId)
                .orElseThrow(() -> new RuntimeException("Endpoint not found"));

        // Make sure users can only see their own endpoint stats
        if (!endpoint.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        long total = checkResultRepository.countTotalByEndpointId(endpointId);
        long successes = checkResultRepository.countSuccessByEndpointId(endpointId);
        Double avgResponseTime = checkResultRepository.avgResponseTimeByEndpointId(endpointId);

        // Calculate uptime percentage
        double uptimePercent = total > 0 ? (successes * 100.0 / total) : 0;

        return new EndpointStatsResponse(
                endpoint.getName(),
                endpoint.getUrl(),
                endpoint.getStatus(),
                Math.round(uptimePercent * 100.0) / 100.0,
                avgResponseTime != null ? Math.round(avgResponseTime) : 0,
                endpoint.getLastCheckedAt(),
                checkResultRepository.findTop50ByEndpointIdOrderByCheckedAtDesc(endpointId)
        );
    }
}
/**
```

        ---

        **Three things this service handles:**

        **1. `addEndpoint`** — before saving, it checks if the user is on the FREE plan and already has 3 endpoints. If so, it blocks them and throws an error nudging them to upgrade. This is your **monetization gate**.

        **2. `deleteEndpoint` and `getStats`** — both verify that the endpoint actually belongs to the requesting user before doing anything. This is important — without this check, any logged-in user could delete or view someone else's endpoints just by guessing an ID.

        **3. Uptime calculation:**
        ```
uptimePercent = (successes / total) * 100
 **/