package com.traceguard.controller;

import com.traceguard.dto.ApiRequest;
import com.traceguard.entity.*;
import com.traceguard.repository.MonitoredApiRepository;
import com.traceguard.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final ApiService apiService;
    private final MonitorService monitorService;
    private final MonitoredApiRepository apiRepository;

    public ApiController(ApiService apiService, MonitorService monitorService, MonitoredApiRepository apiRepository) {
        this.apiService = apiService; this.monitorService = monitorService; this.apiRepository = apiRepository;
    }
    @GetMapping("/apis") public List<MonitoredApi> allApis() { return apiService.findAll(); }
    @PostMapping("/apis") public MonitoredApi create(@Valid @RequestBody ApiRequest request) { return apiService.create(request); }
    @PutMapping("/apis/{id}") public MonitoredApi update(@PathVariable Long id, @Valid @RequestBody ApiRequest request) { return apiService.update(id, request); }
    @DeleteMapping("/apis/{id}") public Map<String,String> delete(@PathVariable Long id) {
        apiService.delete(id); return Map.of("message", "API deleted");
    }
    @PostMapping("/apis/{id}/check") public MonitorCheck check(@PathVariable Long id) { return monitorService.check(id); }
    @GetMapping("/apis/{id}/history") public List<MonitorCheck> history(@PathVariable Long id) { return monitorService.history(id); }
    @GetMapping("/checks/recent") public List<MonitorCheck> recent() { return monitorService.recentHistory(); }
    @GetMapping("/dashboard")
    public Map<String,Object> dashboard() {
        List<MonitoredApi> apis = apiService.findAll();
        long up = apis.stream().filter(a -> "UP".equals(a.getCurrentStatus())).count();
        long down = apis.stream().filter(a -> "DOWN".equals(a.getCurrentStatus())).count();
        double avg = apis.stream().filter(a -> a.getLastCheckedAt() != null)
                .mapToLong(a -> {
                    List<MonitorCheck> h = monitorService.history(a.getId());
                    return h.isEmpty() ? 0 : h.get(0).getResponseTimeMs();
                }).average().orElse(0);
        return Map.of("totalApis", apis.size(), "upApis", up, "downApis", down,
                "unknownApis", apis.size()-up-down, "averageResponseTimeMs", Math.round(avg));
    }
}
