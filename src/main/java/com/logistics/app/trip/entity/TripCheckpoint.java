package com.logistics.app.trip.entity;

import com.logistics.app.common.entity.SimpleAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "trip_checkpoints")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false, of = "id")
public class TripCheckpoint extends SimpleAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(name = "reached_at", nullable = false)
    private Instant reachedAt;

    @Column(length = 300)
    private String notes;
}
