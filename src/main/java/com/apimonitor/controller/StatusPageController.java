package com.apimonitor.controller;

import com.apimonitor.dto.StatusPageResponse;
import com.apimonitor.model.MonitoredEndpoint;
import com.apimonitor.model.User;
import com.apimonitor.repository.CheckResultRepository;
import com.apimonitor.repository.MonitoredEndpointRepository;
import com.apimonitor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/status")
@RequiredArgsConstructor
public class StatusPageController {

    private final UserRepository userRepository;
    private final MonitoredEndpointRepository endpointRepository;
    private final CheckResultRepository checkResultRepository;

    // GET /api/status/{username}
    // Fully PUBLIC — no JWT needed, anyone can call this
    @GetMapping("/{username}")
    public ResponseEntity<StatusPageResponse> getStatusPage(
            @PathVariable String username) {

        // Find user by name — return 404 if not found
        User user = userRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get all active endpoints for this user
        List<MonitoredEndpoint> endpoints =
                endpointRepository.findByUserId(user.getId());

        // Build the endpoint status list with stats for each
        List<StatusPageResponse.EndpointStatus> endpointStatuses = endpoints.stream()
                .map(endpoint -> {
                    long total = checkResultRepository
                            .countTotalByEndpointId(endpoint.getId());
                    long successes = checkResultRepository
                            .countSuccessByEndpointId(endpoint.getId());
                    Double avgResponse = checkResultRepository
                            .avgResponseTimeByEndpointId(endpoint.getId());

                    double uptimePercent = total > 0
                            ? Math.round((successes * 100.0 / total) * 100.0) / 100.0
                            : 0;
                    long avgResponseTimeMs = avgResponse != null
                            ? Math.round(avgResponse)
                            : 0;

                    return new StatusPageResponse.EndpointStatus(
                            endpoint.getName(),
                            endpoint.getUrl(),
                            endpoint.getStatus(),
                            uptimePercent,
                            avgResponseTimeMs
                    );
                })
                .toList();

        // Calculate overall status
        long downCount = endpointStatuses.stream()
                .filter(e -> "DOWN".equals(e.getStatus()))
                .count();
        long upCount = endpointStatuses.stream()
                .filter(e -> "UP".equals(e.getStatus()))
                .count();

        String overallStatus;
        if (downCount == 0) {
            overallStatus = "ALL_UP";
        } else if (downCount == endpoints.size()) {
            overallStatus = "ALL_DOWN";
        } else {
            overallStatus = "SOME_DOWN";
        }

        StatusPageResponse response = new StatusPageResponse(
                user.getName(),
                overallStatus,
                endpoints.size(),
                (int) upCount,
                (int) downCount,
                endpointStatuses
        );

        return ResponseEntity.ok(response);
    }
}