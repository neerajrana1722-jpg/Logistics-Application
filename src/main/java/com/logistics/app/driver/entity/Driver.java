package com.logistics.app.driver.entity;

import com.logistics.app.common.entity.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false, of = "id")
public class Driver extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 300)
    private String address;

    @Column(name = "license_number", nullable = false, length = 30)
    private String licenseNumber;

    @Column(name = "license_expiry", nullable = false)
    private LocalDate licenseExpiry;

    @Column(name = "aadhaar_number", length = 20)
    private String aadhaarNumber;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "photo_path", length = 500)
    private String photoPath;

    @Column(name = "emergency_contact_name", length = 150)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DriverStatus status = DriverStatus.AVAILABLE;

    /** Never render {@link #aadhaarNumber} directly in the UI - only this masked form. */
    @Transient
    public String getMaskedAadhaar() {
        if (aadhaarNumber == null || aadhaarNumber.length() < 4) {
            return "XXXX-XXXX-XXXX";
        }
        String last4 = aadhaarNumber.substring(aadhaarNumber.length() - 4);
        return "XXXX-XXXX-" + last4;
    }
}
