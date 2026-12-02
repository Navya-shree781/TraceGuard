package com.traceguard.service;

import com.traceguard.dto.ApiRequest;
import com.traceguard.entity.MonitoredApi;
import com.traceguard.repository.MonitoredApiRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ApiService {
    private final MonitoredApiRepository repository;
    private final UrlSafety urlSafety;
    private final com.traceguard.repository.MonitorCheckRepository checkRepository;
    public ApiService(MonitoredApiRepository repository, UrlSafety urlSafety, com.traceguard.repository.MonitorCheckRepository checkRepository) {
        this.repository = repository; this.urlSafety = urlSafety; this.checkRepository = checkRepository;
    }
    public List<MonitoredApi> findAll() { return repository.findAll(); }
    public MonitoredApi create(ApiRequest request) {
        urlSafety.validate(request.getUrl());
        MonitoredApi api = new MonitoredApi();
        api.setName(request.getName().trim());
        api.setUrl(request.getUrl().trim());
        api.setMethod("GET");
        return repository.save(api);
    }
    public MonitoredApi update(Long id, ApiRequest request) {
        urlSafety.validate(request.getUrl());
        MonitoredApi api = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("API not found"));
        api.setName(request.getName().trim()); api.setUrl(request.getUrl().trim());
        return repository.save(api);
    }
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new IllegalArgumentException("API not found");
        checkRepository.deleteByMonitoredApiId(id);
        repository.deleteById(id);
    }
}
