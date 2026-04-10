package com.apimonitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class StatusPageResponse {

    private String ownerName;          // e.g. "Test"
    private String overallStatus;      // "ALL_UP", "SOME_DOWN", "ALL_DOWN"
    private int totalEndpoints;        // total number of endpoints
    private int upCount;               // how many are UP
    private int downCount;             // how many are DOWN
    private List<EndpointStatus> endpoints; // list of each endpoint's status

    @Data
    @AllArgsConstructor
    public static class EndpointStatus {
        private String name;           // e.g. "Test API"
        private String url;            // e.g. "https://httpbin.org/status/200"
        private String status;         // "UP", "DOWN", "UNKNOWN"
        private double uptimePercent;  // e.g. 97.59
        private long avgResponseTimeMs; // e.g. 2072
    }
}