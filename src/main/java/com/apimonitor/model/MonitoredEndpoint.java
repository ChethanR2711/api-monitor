package com.apimonitor.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "monitored_endpoints")
@Data
public class MonitoredEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;            // e.g. "Production API"

    @Column(nullable = false)
    private String url;             // e.g. "https://api.myapp.com/health"

    @Column(nullable = false)
    private String method = "GET";  // GET or POST

    // 5 mins for FREE plan, 1 min for PRO plan
    @Column(nullable = false)
    private int checkIntervalMinutes = 5;

    @Column(nullable = false)
    private boolean active = true;

    // Current status: UP, DOWN, UNKNOWN
    @Column(nullable = false)
    private String status = "UNKNOWN";

    private LocalDateTime lastCheckedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Tracks consecutive failures before sending alert
    @Column(nullable = false)
    private int consecutiveFailures = 0;

    @ToString.Exclude
    @JsonIgnore
    @OneToMany(mappedBy = "endpoint", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CheckResult> checkResults;
}