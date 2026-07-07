package com.logistics.app.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "state_codes")
@Getter
@Setter
public class StateCode {

    @Id
    @Column(name = "gst_state_code", length = 2)
    private String gstStateCode;

    @Column(name = "state_name", nullable = false, length = 100)
    private String stateName;
}
