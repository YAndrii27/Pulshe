package com.yandrii27.pulshe.persistence.repository;

import com.yandrii27.pulshe.persistence.entity.MonitoredWebsite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredWebsiteRepository
        extends JpaRepository<MonitoredWebsite, Long> {
}
