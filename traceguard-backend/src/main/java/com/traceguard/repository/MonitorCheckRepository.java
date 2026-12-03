
package com.traceguard.repository;

import com.traceguard.entity.MonitorCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonitorCheckRepository extends JpaRepository<MonitorCheck, Long> {

    // Existing methods
    List<MonitorCheck> findTop50ByMonitoredApiIdOrderByCheckedAtDesc(Long apiId);

    List<MonitorCheck> findTop100ByOrderByCheckedAtDesc();

    void deleteByMonitoredApiId(Long apiId);

    // User-specific monitoring history
    List<MonitorCheck> findTop50ByMonitoredApi_IdAndMonitoredApi_User_IdOrderByCheckedAtDesc(
            Long apiId, Long userId
    );

    List<MonitorCheck> findTop100ByMonitoredApi_User_IdOrderByCheckedAtDesc(
            Long userId
    );
}
