package com.traceguard.repository;

import com.traceguard.entity.MonitorCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MonitorCheckRepository extends JpaRepository<MonitorCheck, Long> {
    List<MonitorCheck> findTop50ByMonitoredApiIdOrderByCheckedAtDesc(Long apiId);
    List<MonitorCheck> findTop100ByOrderByCheckedAtDesc();
    void deleteByMonitoredApiId(Long apiId);
}
