package com.apimonitor.repository;

import com.apimonitor.model.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {

    // Fetch last 50 check results for an endpoint — used in dashboard
    /**
     SELECT * FROM check_results
     WHERE endpoint_id = ?
     ORDER BY checked_at DESC
     LIMIT 50
     **/
    List<CheckResult> findTop50ByEndpointIdOrderByCheckedAtDesc(Long endpointId);

    // Count how many checks were successful for an endpoint
    @Query("SELECT COUNT(c) FROM CheckResult c WHERE c.endpoint.id = :endpointId AND c.success = true")
    long countSuccessByEndpointId(@Param("endpointId") Long endpointId);

    // Count total checks ever done for an endpoint
    @Query("SELECT COUNT(c) FROM CheckResult c WHERE c.endpoint.id = :endpointId")
    long countTotalByEndpointId(@Param("endpointId") Long endpointId);

    // Calculate average response time for an endpoint
    @Query("SELECT AVG(c.responseTimeMs) FROM CheckResult c WHERE c.endpoint.id = :endpointId")
    Double avgResponseTimeByEndpointId(@Param("endpointId") Long endpointId);
}