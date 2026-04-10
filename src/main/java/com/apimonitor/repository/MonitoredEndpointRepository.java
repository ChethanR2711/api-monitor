package com.apimonitor.repository;

import com.apimonitor.model.MonitoredEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MonitoredEndpointRepository extends JpaRepository<MonitoredEndpoint, Long> {

    // Get all endpoints belonging to a specific user
    List<MonitoredEndpoint> findByUserId(Long userId);

    // Get all active endpoints — used by the scheduler to know what to ping
    @Query("SELECT e FROM MonitoredEndpoint e JOIN FETCH e.user WHERE e.active = true")
    List<MonitoredEndpoint> findAllActive();

    // Count how many endpoints a user has — used to enforce free plan limit
    long countByUserId(Long userId);
}