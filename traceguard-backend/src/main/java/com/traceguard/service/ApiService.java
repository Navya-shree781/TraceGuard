
package com.traceguard.service;

import com.traceguard.dto.ApiRequest;
import com.traceguard.entity.AppUser;
import com.traceguard.entity.MonitoredApi;
import com.traceguard.repository.MonitoredApiRepository;
import com.traceguard.repository.MonitorCheckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.traceguard.exception.ApiNotFoundException;

import java.util.List;

@Service
public class ApiService {

    private final MonitoredApiRepository repository;
    private final UrlSafety urlSafety;
    private final MonitorCheckRepository checkRepository;

    public ApiService(
            MonitoredApiRepository repository,
            UrlSafety urlSafety,
            MonitorCheckRepository checkRepository) {

        this.repository = repository;
        this.urlSafety = urlSafety;
        this.checkRepository = checkRepository;
    }

    // Retrieve APIs belonging only to the logged-in user
    public List<MonitoredApi> findAll(Long userId) {
        return repository.findAllByUser_Id(userId);
    }

    // Create an API for the logged-in user
    public MonitoredApi create(ApiRequest request, AppUser user) {

        urlSafety.validate(request.getUrl());

        MonitoredApi api = new MonitoredApi();
        api.setName(request.getName().trim());
        api.setUrl(request.getUrl().trim());
        api.setMethod("GET");
        api.setUser(user);

        return repository.save(api);
    }

    // Update only the logged-in user's API
    public MonitoredApi update(Long id, ApiRequest request, Long userId) {

        urlSafety.validate(request.getUrl());

        MonitoredApi api = repository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new ApiNotFoundException("API not found"));

        api.setName(request.getName().trim());
        api.setUrl(request.getUrl().trim());

        return repository.save(api);
    }

    // Delete only the logged-in user's API
    @Transactional
    public void delete(Long id, Long userId) {

        MonitoredApi api = repository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new ApiNotFoundException("API not found"));

        checkRepository.deleteByMonitoredApiId(id);
        repository.delete(api);
    }
}
