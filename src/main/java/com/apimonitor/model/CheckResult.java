package com.apimonitor.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "check_results")
@Data
public class CheckResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private MonitoredEndpoint endpoint;

    @Column(nullable = false)
    private boolean success;        // true = UP, false = DOWN

    private int statusCode;         // HTTP status code e.g. 200, 404, 500

    private long responseTimeMs;    // how fast the endpoint responded in milliseconds

    private String errorMessage;    // if failed, what went wrong

    @Column(nullable = false)
    private LocalDateTime checkedAt = LocalDateTime.now();
}