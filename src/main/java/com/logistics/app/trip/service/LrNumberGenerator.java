package com.logistics.app.trip.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LrNumberGenerator {

    private final JdbcTemplate jdbcTemplate;

    public LrNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Draws from the native Postgres sequence rather than a max(id)+1 style query, so
     * concurrent trip creations can never race onto the same LR number.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public String next() {
        Long value = jdbcTemplate.queryForObject("select nextval('trip_lr_seq')", Long.class);
        return "LR" + String.format("%06d", value);
    }
}
