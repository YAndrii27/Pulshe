package com.yandrii27.pulshe.persistence.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "monitored_websites")
public class MonitoredWebsite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private int checkInterval;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private Instant nextCheck;
}
