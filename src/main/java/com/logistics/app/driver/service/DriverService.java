package com.logistics.app.driver.service;

import com.logistics.app.common.storage.FileStorageService;
import com.logistics.app.driver.dto.DriverForm;
import com.logistics.app.driver.entity.Driver;
import com.logistics.app.driver.entity.DriverVehicleAssignment;
import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.driver.repository.DriverVehicleAssignmentRepository;
import com.logistics.app.vehicle.entity.Vehicle;
import com.logistics.app.vehicle.service.VehicleService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverVehicleAssignmentRepository assignmentRepository;
    private final VehicleService vehicleService;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<Driver> findAll() {
        return driverRepository.findByDeletedFalseOrderByName();
    }

    @Transactional(readOnly = true)
    public Driver getOrThrow(Long id) {
        return driverRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Driver not found: " + id));
    }

    @Transactional(readOnly = true)
    public boolean isLicenseNumberTaken(String licenseNumber, Long excludeId) {
        return excludeId == null
                ? driverRepository.existsByLicenseNumberAndDeletedFalse(licenseNumber)
                : driverRepository.existsByLicenseNumberAndDeletedFalseAndIdNot(licenseNumber, excludeId);
    }

    public Driver create(DriverForm form) {
        Driver driver = new Driver();
        applyForm(driver, form);
        return driverRepository.save(driver);
    }

    public Driver update(Long id, DriverForm form) {
        Driver driver = getOrThrow(id);
        applyForm(driver, form);
        return driverRepository.save(driver);
    }

    public void softDelete(Long id) {
        Driver driver = getOrThrow(id);
        driver.setDeleted(true);
        driverRepository.save(driver);
    }

    private void applyForm(Driver driver, DriverForm form) {
        driver.setName(form.getName());
        driver.setPhone(form.getPhone());
        driver.setAddress(form.getAddress());
        driver.setLicenseNumber(form.getLicenseNumber().toUpperCase());
        driver.setLicenseExpiry(form.getLicenseExpiry());
        driver.setAadhaarNumber(form.getAadhaarNumber());
        driver.setJoiningDate(form.getJoiningDate());
        driver.setEmergencyContactName(form.getEmergencyContactName());
        driver.setEmergencyContactPhone(form.getEmergencyContactPhone());
        driver.setStatus(form.getStatus());

        if (form.getPhoto() != null && !form.getPhoto().isEmpty()) {
            String storedPath = fileStorageService.store(form.getPhoto(), "drivers/photos");
            driver.setPhotoPath(storedPath);
        }
    }

    @Transactional(readOnly = true)
    public List<Driver> findLicensesExpiringWithin(int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        return driverRepository.findByDeletedFalseOrderByName().stream()
                .filter(d -> !d.getLicenseExpiry().isAfter(threshold))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DriverVehicleAssignment> getAssignmentHistory(Long driverId) {
        return assignmentRepository.findByDriverIdOrderByAssignedAtDesc(driverId);
    }

    /**
     * Ends any active assignment for this driver and this vehicle (each can have at most
     * one active pairing, enforced at the DB layer too via partial unique indexes), then
     * opens a new one.
     */
    public DriverVehicleAssignment assignVehicle(Long driverId, Long vehicleId) {
        Driver driver = getOrThrow(driverId);
        Vehicle vehicle = vehicleService.getOrThrow(vehicleId);

        assignmentRepository.findByDriverIdAndUnassignedAtIsNull(driverId)
                .ifPresent(a -> a.setUnassignedAt(Instant.now()));
        assignmentRepository.findByVehicleIdAndUnassignedAtIsNull(vehicleId)
                .ifPresent(a -> a.setUnassignedAt(Instant.now()));

        DriverVehicleAssignment assignment = new DriverVehicleAssignment();
        assignment.setDriver(driver);
        assignment.setVehicle(vehicle);
        return assignmentRepository.save(assignment);
    }

    public void unassignVehicle(Long driverId) {
        assignmentRepository.findByDriverIdAndUnassignedAtIsNull(driverId)
                .ifPresent(a -> a.setUnassignedAt(Instant.now()));
    }
}
