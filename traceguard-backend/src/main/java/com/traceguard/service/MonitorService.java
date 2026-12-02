package com.traceguard.service;

import com.traceguard.entity.*;
import com.traceguard.repository.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitorService {
    private final MonitoredApiRepository apiRepository;
    private final MonitorCheckRepository checkRepository;
    private final UrlSafety urlSafety;
    private final RestClient restClient = RestClient.builder().build();

    public MonitorService(MonitoredApiRepository apiRepository, MonitorCheckRepository checkRepository, UrlSafety urlSafety) {
        this.apiRepository = apiRepository;
        this.checkRepository = checkRepository;
        this.urlSafety = urlSafety;
    }

    @Transactional
    public MonitorCheck check(Long id) {
        MonitoredApi api = apiRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("API not found: " + id));
        URI uri = urlSafety.validate(api.getUrl());
        long start = System.nanoTime();
        Integer status = null;
        String result = "DOWN";
        String message;
        try {
            ResponseEntity<String> response = restClient.get()
                    .uri(uri)
                    .header(HttpHeaders.USER_AGENT, "TraceGuard-Monitor/1.0")
                    .retrieve()
                    .toEntity(String.class);
            status = response.getStatusCode().value();
            result = response.getStatusCode().is2xxSuccessful() ? "UP" : "DOWN";
            message = "HTTP " + status;
        } catch (org.springframework.web.client.HttpStatusCodeException ex) {
            status = ex.getStatusCode().value();
            message = "HTTP " + status;
        } catch (Exception ex) {
            message = ex.getClass().getSimpleName() + ": request failed or timed out";
        }
        long elapsed = (System.nanoTime() - start) / 1_000_000;
        MonitorCheck check = new MonitorCheck();
        check.setMonitoredApi(api);
        check.setCheckedAt(LocalDateTime.now());
        check.setHttpStatus(status);
        check.setResponseTimeMs(elapsed);
        check.setResult(result);
        check.setMessage(message.length() > 990 ? message.substring(0, 990) : message);
        api.setCurrentStatus(result);
        api.setLastCheckedAt(check.getCheckedAt());
        apiRepository.save(api);
        return checkRepository.save(check);
    }

    public List<MonitorCheck> history(Long apiId) {
        return checkRepository.findTop50ByMonitoredApiIdOrderByCheckedAtDesc(apiId);
    }

    public List<MonitorCheck> recentHistory() {
        return checkRepository.findTop100ByOrderByCheckedAtDesc();
    }

    @Transactional
    public void checkAllActive() {
        apiRepository.findAll().stream().filter(MonitoredApi::isActive).forEach(api -> {
            try { check(api.getId()); } catch (Exception ignored) { }
        });
    }
}
