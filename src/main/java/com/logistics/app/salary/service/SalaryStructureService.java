package com.logistics.app.salary.service;

import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.salary.dto.SalaryStructureForm;
import com.logistics.app.salary.entity.DriverSalaryStructure;
import com.logistics.app.salary.repository.DriverSalaryStructureRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class SalaryStructureService {

    private final DriverSalaryStructureRepository structureRepository;
    private final DriverRepository driverRepository;

    @Transactional(readOnly = true)
    public Optional<DriverSalaryStructure> findByDriver(Long driverId) {
        return structureRepository.findByDriverId(driverId);
    }

    public DriverSalaryStructure upsert(Long driverId, SalaryStructureForm form) {
        DriverSalaryStructure structure = structureRepository.findByDriverId(driverId)
                .orElseGet(() -> {
                    DriverSalaryStructure s = new DriverSalaryStructure();
                    s.setDriver(driverRepository.findByIdAndDeletedFalse(driverId)
                            .orElseThrow(() -> new EntityNotFoundException("Driver not found: " + driverId)));
                    return s;
                });
        structure.setSalaryType(form.getSalaryType());
        structure.setFixedMonthlyAmount(form.getFixedMonthlyAmount());
        structure.setPerTripRate(form.getPerTripRate());
        structure.setPerKmRate(form.getPerKmRate());
        return structureRepository.save(structure);
    }
}
