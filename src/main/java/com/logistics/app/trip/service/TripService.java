package com.logistics.app.trip.service;

import com.logistics.app.common.storage.FileStorageService;
import com.logistics.app.customer.entity.Customer;
import com.logistics.app.customer.repository.CustomerRepository;
import com.logistics.app.driver.entity.Driver;
import com.logistics.app.driver.entity.DriverStatus;
import com.logistics.app.driver.repository.DriverRepository;
import com.logistics.app.trip.dto.CheckpointForm;
import com.logistics.app.trip.dto.ExpenseForm;
import com.logistics.app.trip.dto.TripForm;
import com.logistics.app.trip.entity.Trip;
import com.logistics.app.trip.entity.TripCheckpoint;
import com.logistics.app.trip.entity.TripExpense;
import com.logistics.app.trip.entity.TripStatus;
import com.logistics.app.trip.repository.TripCheckpointRepository;
import com.logistics.app.trip.repository.TripExpenseRepository;
import com.logistics.app.trip.repository.TripRepository;
import com.logistics.app.vehicle.entity.Vehicle;
import com.logistics.app.vehicle.entity.VehicleStatus;
import com.logistics.app.vehicle.repository.VehicleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TripService {

    private static final ZoneId DISPLAY_ZONE = ZoneId.of("Asia/Kolkata");

    private final TripRepository tripRepository;
    private final TripCheckpointRepository checkpointRepository;
    private final TripExpenseRepository expenseRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final CustomerRepository customerRepository;
    private final LrNumberGenerator lrNumberGenerator;
    private final FileStorageService fileStorageService;
    private final TripProperties tripProperties;

    @Transactional(readOnly = true)
    public List<Trip> findAll() {
        return tripRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Trip getOrThrow(Long id) {
        return tripRepository.findByIdActive(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Trip> findByDate(LocalDate date) {
        return tripRepository.findByTripDate(date);
    }

    public Trip create(TripForm form) {
        if (tripRepository.existsByVehicleIdAndStatusNotAndDeletedFalse(form.getVehicleId(), TripStatus.CLOSED)) {
            throw new IllegalStateException("This vehicle is already on an active trip");
        }
        if (tripRepository.existsByDriverIdAndStatusNotAndDeletedFalse(form.getDriverId(), TripStatus.CLOSED)) {
            throw new IllegalStateException("This driver is already on an active trip");
        }

        Vehicle vehicle = vehicleRepository.findByIdAndDeletedFalse(form.getVehicleId())
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found: " + form.getVehicleId()));
        Driver driver = driverRepository.findByIdAndDeletedFalse(form.getDriverId())
                .orElseThrow(() -> new EntityNotFoundException("Driver not found: " + form.getDriverId()));
        Customer consignor = customerRepository.findByIdAndDeletedFalse(form.getConsignorId())
                .orElseThrow(() -> new EntityNotFoundException("Consignor not found: " + form.getConsignorId()));
        Customer consignee = customerRepository.findByIdAndDeletedFalse(form.getConsigneeId())
                .orElseThrow(() -> new EntityNotFoundException("Consignee not found: " + form.getConsigneeId()));

        Trip trip = new Trip();
        trip.setLrNumber(lrNumberGenerator.next());
        trip.setVehicle(vehicle);
        trip.setDriver(driver);
        trip.setSource(form.getSource());
        trip.setDestination(form.getDestination());
        trip.setRouteVia(form.getRouteVia());
        trip.setConsignor(consignor);
        trip.setConsignee(consignee);
        trip.setMaterialDescription(form.getMaterialDescription());
        trip.setWeightTons(form.getWeightTons());
        trip.setDistanceKm(form.getDistanceKm());
        trip.setFreightAmount(form.getFreightAmount());
        trip.setAdvancePaid(form.getAdvancePaid() == null ? BigDecimal.ZERO : form.getAdvancePaid());
        trip.setTripDate(form.getTripDate());
        trip.setStatus(TripStatus.PLANNED);

        vehicle.setStatus(VehicleStatus.ON_TRIP);
        driver.setStatus(DriverStatus.ON_TRIP);

        return tripRepository.save(trip);
    }

    public Trip transitionToInTransit(Long tripId) {
        Trip trip = getOrThrow(tripId);
        requireStatus(trip, TripStatus.PLANNED);
        trip.setStatus(TripStatus.IN_TRANSIT);
        return trip;
    }

    public Trip transitionToDelivered(Long tripId) {
        Trip trip = getOrThrow(tripId);
        requireStatus(trip, TripStatus.IN_TRANSIT);
        trip.setStatus(TripStatus.DELIVERED);
        return trip;
    }

    public Trip receivePod(Long tripId, org.springframework.web.multipart.MultipartFile podFile) {
        Trip trip = getOrThrow(tripId);
        requireStatus(trip, TripStatus.DELIVERED);
        if (podFile == null || podFile.isEmpty()) {
            throw new IllegalStateException("A POD file is required to mark this trip as POD Received");
        }
        String storedPath = fileStorageService.store(podFile, "trips/" + tripId + "/pod");
        trip.setPodFilePath(storedPath);
        trip.setStatus(TripStatus.POD_RECEIVED);
        return trip;
    }

    public Trip closeTrip(Long tripId) {
        Trip trip = getOrThrow(tripId);
        requireStatus(trip, TripStatus.POD_RECEIVED);
        if (tripProperties.isRequirePodToClose() && (trip.getPodFilePath() == null || trip.getPodFilePath().isBlank())) {
            throw new IllegalStateException("This trip cannot be closed without a POD upload");
        }
        trip.setStatus(TripStatus.CLOSED);

        Vehicle vehicle = trip.getVehicle();
        if (vehicle.getStatus() == VehicleStatus.ON_TRIP) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
        }
        Driver driver = trip.getDriver();
        if (driver.getStatus() == DriverStatus.ON_TRIP) {
            driver.setStatus(DriverStatus.AVAILABLE);
        }
        return trip;
    }

    private void requireStatus(Trip trip, TripStatus expected) {
        if (trip.getStatus() != expected) {
            throw new IllegalStateException(
                    "Trip must be in " + expected + " status for this action (currently " + trip.getStatus() + ")");
        }
    }

    @Transactional(readOnly = true)
    public List<TripCheckpoint> getCheckpoints(Long tripId) {
        return checkpointRepository.findByTripIdOrderByReachedAtDesc(tripId);
    }

    public TripCheckpoint addCheckpoint(Long tripId, CheckpointForm form) {
        Trip trip = getOrThrow(tripId);
        TripCheckpoint checkpoint = new TripCheckpoint();
        checkpoint.setTrip(trip);
        checkpoint.setLocation(form.getLocation());
        checkpoint.setReachedAt(form.getReachedAt().atZone(DISPLAY_ZONE).toInstant());
        checkpoint.setNotes(form.getNotes());
        return checkpointRepository.save(checkpoint);
    }

    @Transactional(readOnly = true)
    public List<TripExpense> getExpenses(Long tripId) {
        return expenseRepository.findByTripIdOrderByExpenseDateDesc(tripId);
    }

    public TripExpense addExpense(Long tripId, ExpenseForm form) {
        Trip trip = getOrThrow(tripId);
        TripExpense expense = new TripExpense();
        expense.setTrip(trip);
        expense.setExpenseType(form.getExpenseType());
        expense.setExpenseDate(form.getExpenseDate());
        expense.setAmount(form.getAmount());
        expense.setLitres(form.getLitres());
        expense.setPumpName(form.getPumpName());
        expense.setNotes(form.getNotes());
        if (form.getReceipt() != null && !form.getReceipt().isEmpty()) {
            String storedPath = fileStorageService.store(form.getReceipt(), "trips/" + tripId + "/expenses");
            expense.setReceiptFilePath(storedPath);
        }
        return expenseRepository.save(expense);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculatePnl(Trip trip) {
        BigDecimal totalExpenses = expenseRepository.sumAmountByTripId(trip.getId());
        return trip.getFreightAmount()
                .subtract(totalExpenses)
                .subtract(trip.getDriverCostAllocation())
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
