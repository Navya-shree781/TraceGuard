package com.traceguard.scheduler;

import com.traceguard.service.MonitorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitoringScheduler {
    private final MonitorService monitorService;
    public MonitoringScheduler(MonitorService monitorService) { this.monitorService = monitorService; }

    // Runs once per minute. Adjust after considering the number of endpoints and target API policies.
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void monitorActiveApis() { monitorService.checkAllActive(); }
}
