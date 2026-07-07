package com.logistics.app.customer.repository;

import com.logistics.app.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("select c from Customer c left join fetch c.state where c.deleted = false order by c.name")
    List<Customer> findByDeletedFalseOrderByName();

    @Query("select c from Customer c left join fetch c.state where c.id = :id and c.deleted = false")
    Optional<Customer> findByIdAndDeletedFalse(Long id);

    boolean existsByGstinAndDeletedFalse(String gstin);

    boolean existsByGstinAndDeletedFalseAndIdNot(String gstin, Long id);
}
