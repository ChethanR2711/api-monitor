package com.apimonitor.controller;

import com.apimonitor.dto.EndpointRequest;
import com.apimonitor.dto.EndpointStatsResponse;
import com.apimonitor.model.MonitoredEndpoint;
import com.apimonitor.model.User;
import com.apimonitor.service.EndpointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class EndpointController {

    private final EndpointService endpointService;

    // GET /api/endpoints
    // Returns all endpoints belonging to the logged in user
    @GetMapping
    public ResponseEntity<List<MonitoredEndpoint>> getMyEndpoints(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(endpointService.getUserEndpoints(user.getId()));
    }

    // POST /api/endpoints
    // Add a new endpoint to monitor
    @PostMapping
    public ResponseEntity<MonitoredEndpoint> addEndpoint(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody EndpointRequest request) {
        return ResponseEntity.ok(endpointService.addEndpoint(user, request));
    }

    // DELETE /api/endpoints/{id}
    // Remove an endpoint
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEndpoint(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        endpointService.deleteEndpoint(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    // GET /api/endpoints/{id}/stats
    // Get uptime %, avg response time and last 50 checks for an endpoint
    @GetMapping("/{id}/stats")
    public ResponseEntity<EndpointStatsResponse> getStats(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(endpointService.getStats(id, user.getId()));
    }
}