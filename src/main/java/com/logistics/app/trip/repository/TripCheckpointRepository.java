package com.logistics.app.trip.repository;

import com.logistics.app.trip.entity.TripCheckpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripCheckpointRepository extends JpaRepository<TripCheckpoint, Long> {

    List<TripCheckpoint> findByTripIdOrderByReachedAtDesc(Long tripId);
}
