package com.logistics.app.customer.repository;

import com.logistics.app.customer.entity.StateCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StateCodeRepository extends JpaRepository<StateCode, String> {

    List<StateCode> findAllByOrderByStateNameAsc();
}
