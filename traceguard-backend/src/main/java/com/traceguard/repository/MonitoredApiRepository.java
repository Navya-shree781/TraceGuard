
package com.traceguard.repository;

import com.traceguard.entity.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, Long> {

    // Retrieve APIs belonging to a specific user
    List<MonitoredApi> findAllByUser_Id(Long userId);

    // Retrieve an API only if it belongs to the specified user
    Optional<MonitoredApi> findByIdAndUser_Id(Long id, Long userId);

    // Retrieve all active APIs for the monitoring scheduler
    List<MonitoredApi> findAllByActiveTrue();
}
