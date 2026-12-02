package com.traceguard.repository;

import com.traceguard.entity.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, Long> {}
