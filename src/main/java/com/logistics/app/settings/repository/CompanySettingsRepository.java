package com.logistics.app.settings.repository;

import com.logistics.app.settings.entity.CompanySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CompanySettingsRepository extends JpaRepository<CompanySettings, Long> {

    @Query("select s from CompanySettings s left join fetch s.state where s.id = 1")
    Optional<CompanySettings> findSingleton();
}
