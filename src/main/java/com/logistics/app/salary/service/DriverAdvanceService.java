package com.logistics.app.salary.service;

import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.salary.dto.AdvanceForm;
import com.logistics.app.salary.entity.DriverAdvance;
import com.logistics.app.salary.repository.DriverAdvanceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DriverAdvanceService {

    private final DriverAdvanceRepository advanceRepository;
    private final DriverRepository driverRepository;

    @Transactional(readOnly = true)
    public List<DriverAdvance> findByDriver(Long driverId) {
        return advanceRepository.findByDriverIdAndDeletedFalseOrderByAdvanceDateDesc(driverId);
    }

    public DriverAdvance create(Long driverId, AdvanceForm form) {
        DriverAdvance advance = new DriverAdvance();
        advance.setDriver(driverRepository.findByIdAndDeletedFalse(driverId)
                .orElseThrow(() -> new EntityNotFoundException("Driver not found: " + driverId)));
        advance.setAdvanceDate(form.getAdvanceDate());
        advance.setAmount(form.getAmount());
        advance.setReason(form.getReason());
        return advanceRepository.save(advance);
    }
}
