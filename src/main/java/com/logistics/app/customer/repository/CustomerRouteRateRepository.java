package com.logistics.app.customer.repository;

import com.logistics.app.customer.entity.CustomerRouteRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRouteRateRepository extends JpaRepository<CustomerRouteRate, Long> {

    List<CustomerRouteRate> findByCustomerIdAndDeletedFalseOrderBySourceAscDestinationAsc(Long customerId);

    Optional<CustomerRouteRate> findByCustomerIdAndSourceAndDestinationAndDeletedFalse(
            Long customerId, String source, String destination);
}
