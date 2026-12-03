
package com.traceguard.service;

import com.traceguard.entity.*;
import com.traceguard.repository.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import com.traceguard.exception.ApiNotFoundException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitorService {

    private final MonitoredApiRepository apiRepository;
    private final MonitorCheckRepository checkRepository;
    private final UrlSafety urlSafety;

    private final RestClient restClient = RestClient.builder().build();

    public MonitorService(
            MonitoredApiRepository apiRepository,
            MonitorCheckRepository checkRepository,
            UrlSafety urlSafety) {

        this.apiRepository = apiRepository;
        this.checkRepository = checkRepository;
        this.urlSafety = urlSafety;
    }

    // Manual check: verify API ownership first
    @Transactional
    public MonitorCheck check(Long id, Long userId) {

        MonitoredApi api = apiRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new ApiNotFoundException("API not found"));

        return performCheck(api);
    }

    // Perform the actual API monitoring operation
    private MonitorCheck performCheck(MonitoredApi api) {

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

            result = response.getStatusCode().is2xxSuccessful()
                    ? "UP"
                    : "DOWN";

            message = "HTTP " + status;

        } catch (org.springframework.web.client.HttpStatusCodeException ex) {

            status = ex.getStatusCode().value();
            message = "HTTP " + status;

        } catch (Exception ex) {

            message = ex.getClass().getSimpleName()
                    + ": request failed or timed out";
        }

        long elapsed = (System.nanoTime() - start) / 1_000_000;

        MonitorCheck check = new MonitorCheck();

        check.setMonitoredApi(api);
        check.setCheckedAt(LocalDateTime.now());
        check.setHttpStatus(status);
        check.setResponseTimeMs(elapsed);
        check.setResult(result);

        check.setMessage(
                message.length() > 990
                        ? message.substring(0, 990)
                        : message
        );

        api.setCurrentStatus(result);
        api.setLastCheckedAt(check.getCheckedAt());

        apiRepository.save(api);

        return checkRepository.save(check);
    }

    // Retrieve history only if the API belongs to the user
    public List<MonitorCheck> history(Long apiId, Long userId) {

        apiRepository.findByIdAndUser_Id(apiId, userId)
                .orElseThrow(() ->
                        new ApiNotFoundException("API not found"));

        return checkRepository
                .findTop50ByMonitoredApi_IdAndMonitoredApi_User_IdOrderByCheckedAtDesc(
                        apiId, userId
                );
    }

    // Retrieve recent history belonging only to the user
    public List<MonitorCheck> recentHistory(Long userId) {

        return checkRepository
                .findTop100ByMonitoredApi_User_IdOrderByCheckedAtDesc(userId);
    }

    // Scheduler: monitor all active APIs, regardless of owner
    @Transactional
    public void checkAllActive() {

        apiRepository.findAllByActiveTrue().forEach(api -> {

            try {
                performCheck(api);
            } catch (Exception ignored) {
                // Continue monitoring the remaining APIs
            }
        });
    }
}
