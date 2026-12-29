package com.yandrii27.pulshe.persistence.entity;

import com.yandrii27.pulshe.domain.model.CheckStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "uptime_check")
public class UptimeCheck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private MonitoredWebsite website;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    @Column(nullable = true)
    private Integer httpStatusCode;

    @Column(nullable = false)
    private long responseTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckStatus checkStatus;

    @Column(nullable = true)
    private String error;
}
