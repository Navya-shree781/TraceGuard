
package com.traceguard.controller;

import com.traceguard.dto.ApiRequest;
import com.traceguard.entity.*;
import com.traceguard.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ApiService apiService;
    private final MonitorService monitorService;
    private final CurrentUserService currentUserService;

    public ApiController(
            ApiService apiService,
            MonitorService monitorService,
            CurrentUserService currentUserService) {

        this.apiService = apiService;
        this.monitorService = monitorService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/apis")
    public List<MonitoredApi> allApis() {
        Long userId = currentUserService.getCurrentUser().getId();
        return apiService.findAll(userId);
    }

    @PostMapping("/apis")
    public MonitoredApi create(
            @Valid @RequestBody ApiRequest request) {

        return apiService.create(
                request,
                currentUserService.getCurrentUser()
        );
    }

    @PutMapping("/apis/{id}")
    public MonitoredApi update(
            @PathVariable Long id,
            @Valid @RequestBody ApiRequest request) {

        Long userId = currentUserService.getCurrentUser().getId();
        return apiService.update(id, request, userId);
    }

    @DeleteMapping("/apis/{id}")
    public Map<String, String> delete(@PathVariable Long id) {

        Long userId = currentUserService.getCurrentUser().getId();
        apiService.delete(id, userId);

        return Map.of("message", "API deleted");
    }

    @PostMapping("/apis/{id}/check")
    public MonitorCheck check(@PathVariable Long id) {

        Long userId = currentUserService.getCurrentUser().getId();
        return monitorService.check(id, userId);
    }

    @GetMapping("/apis/{id}/history")
    public List<MonitorCheck> history(@PathVariable Long id) {

        Long userId = currentUserService.getCurrentUser().getId();
        return monitorService.history(id, userId);
    }

    @GetMapping("/checks/recent")
    public List<MonitorCheck> recent() {

        Long userId = currentUserService.getCurrentUser().getId();
        return monitorService.recentHistory(userId);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {

        Long userId = currentUserService.getCurrentUser().getId();

        List<MonitoredApi> apis = apiService.findAll(userId);

        long up = apis.stream()
                .filter(a -> "UP".equals(a.getCurrentStatus()))
                .count();

        long down = apis.stream()
                .filter(a -> "DOWN".equals(a.getCurrentStatus()))
                .count();

        double avg = apis.stream()
                .filter(a -> a.getLastCheckedAt() != null)
                .mapToLong(a -> {
                    List<MonitorCheck> history =
                            monitorService.history(a.getId(), userId);

                    return history.isEmpty()
                            ? 0
                            : history.get(0).getResponseTimeMs();
                })
                .average()
                .orElse(0);

        return Map.of(
                "totalApis", apis.size(),
                "upApis", up,
                "downApis", down,
                "unknownApis", apis.size() - up - down,
                "averageResponseTimeMs", Math.round(avg)
        );
    }
}
