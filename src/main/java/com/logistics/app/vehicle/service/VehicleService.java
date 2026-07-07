package com.logistics.app.vehicle.service;

import com.logistics.app.common.storage.FileStorageService;
import com.logistics.app.vehicle.dto.MaintenanceLogForm;
import com.logistics.app.vehicle.dto.VehicleDocumentForm;
import com.logistics.app.vehicle.dto.VehicleForm;
import com.logistics.app.vehicle.entity.Vehicle;
import com.logistics.app.vehicle.entity.VehicleDocument;
import com.logistics.app.vehicle.entity.VehicleMaintenanceLog;
import com.logistics.app.vehicle.repository.VehicleDocumentRepository;
import com.logistics.app.vehicle.repository.VehicleMaintenanceLogRepository;
import com.logistics.app.vehicle.repository.VehicleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleDocumentRepository vehicleDocumentRepository;
    private final VehicleMaintenanceLogRepository maintenanceLogRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<Vehicle> findAll() {
        return vehicleRepository.findByDeletedFalseOrderByRegistrationNumber();
    }

    @Transactional(readOnly = true)
    public Vehicle getOrThrow(Long id) {
        return vehicleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found: " + id));
    }

    @Transactional(readOnly = true)
    public boolean isRegistrationNumberTaken(String registrationNumber, Long excludeId) {
        return excludeId == null
                ? vehicleRepository.existsByRegistrationNumberAndDeletedFalse(registrationNumber)
                : vehicleRepository.existsByRegistrationNumberAndDeletedFalseAndIdNot(registrationNumber, excludeId);
    }

    public Vehicle create(VehicleForm form) {
        Vehicle vehicle = new Vehicle();
        applyForm(vehicle, form);
        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(Long id, VehicleForm form) {
        Vehicle vehicle = getOrThrow(id);
        applyForm(vehicle, form);
        return vehicleRepository.save(vehicle);
    }

    public void softDelete(Long id) {
        Vehicle vehicle = getOrThrow(id);
        vehicle.setDeleted(true);
        vehicleRepository.save(vehicle);
    }

    private void applyForm(Vehicle vehicle, VehicleForm form) {
        vehicle.setRegistrationNumber(form.getRegistrationNumber().toUpperCase());
        vehicle.setVehicleType(form.getVehicleType());
        vehicle.setCapacityTons(form.getCapacityTons());
        vehicle.setModel(form.getModel());
        vehicle.setManufactureYear(form.getManufactureYear());
        vehicle.setChassisNumber(form.getChassisNumber());
        vehicle.setEngineNumber(form.getEngineNumber());
        vehicle.setOwnerType(form.getOwnerType());
        vehicle.setStatus(form.getStatus());
        vehicle.setCurrentLocation(form.getCurrentLocation());
        if (form.getCurrentLocation() != null && !form.getCurrentLocation().isBlank()) {
            vehicle.setLastLocationAt(java.time.Instant.now());
        }
    }

    @Transactional(readOnly = true)
    public List<VehicleDocument> getDocuments(Long vehicleId) {
        return vehicleDocumentRepository.findByVehicleIdOrderByDocumentType(vehicleId);
    }

    public VehicleDocument upsertDocument(Long vehicleId, VehicleDocumentForm form) {
        Vehicle vehicle = getOrThrow(vehicleId);
        VehicleDocument document = vehicleDocumentRepository
                .findByVehicleIdAndDocumentType(vehicleId, form.getDocumentType())
                .orElseGet(VehicleDocument::new);

        document.setVehicle(vehicle);
        document.setDocumentType(form.getDocumentType());
        document.setDocumentNumber(form.getDocumentNumber());
        document.setIssueDate(form.getIssueDate());
        document.setExpiryDate(form.getExpiryDate());

        if (form.getFile() != null && !form.getFile().isEmpty()) {
            String storedPath = fileStorageService.store(form.getFile(), "vehicles/" + vehicleId + "/documents");
            document.setFilePath(storedPath);
        }

        return vehicleDocumentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public List<VehicleDocument> findDocumentsExpiringWithin(int days) {
        return vehicleDocumentRepository.findExpiringBy(LocalDate.now().plusDays(days));
    }

    @Transactional(readOnly = true)
    public List<VehicleMaintenanceLog> getMaintenanceLog(Long vehicleId) {
        return maintenanceLogRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId);
    }

    public VehicleMaintenanceLog addMaintenanceLog(Long vehicleId, MaintenanceLogForm form) {
        Vehicle vehicle = getOrThrow(vehicleId);
        VehicleMaintenanceLog log = new VehicleMaintenanceLog();
        log.setVehicle(vehicle);
        log.setServiceDate(form.getServiceDate());
        log.setOdometerReading(form.getOdometerReading());
        log.setCost(form.getCost());
        log.setWorkshop(form.getWorkshop());
        log.setNextServiceDue(form.getNextServiceDue());
        log.setNotes(form.getNotes());
        return maintenanceLogRepository.save(log);
    }
}
