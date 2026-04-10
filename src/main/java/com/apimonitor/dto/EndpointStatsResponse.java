package com.apimonitor.dto;

import com.apimonitor.model.CheckResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class EndpointStatsResponse {

    private String name;                    // e.g. "Production API"
    private String url;                     // e.g. "https://api.myapp.com/health"
    private String currentStatus;           // UP, DOWN or UNKNOWN
    private double uptimePercent;           // e.g. 99.87
    private long avgResponseTimeMs;         // e.g. 243
    private LocalDateTime lastChecked;      // e.g. 2025-03-15T10:30:00
    private List<CheckResult> recentChecks; // last 50 checks
}