package com.yandrii27.pulshe.persistence.repository;

import com.yandrii27.pulshe.persistence.entity.UptimeCheck;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UptimeCheckRepository
        extends JpaRepository<UptimeCheck, Long> {
}
