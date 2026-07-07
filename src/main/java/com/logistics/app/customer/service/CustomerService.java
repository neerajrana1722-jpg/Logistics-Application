package com.logistics.app.customer.service;

import com.logistics.app.customer.dto.CustomerForm;
import com.logistics.app.customer.dto.RouteRateForm;
import com.logistics.app.customer.entity.Customer;
import com.logistics.app.customer.entity.CustomerRouteRate;
import com.logistics.app.customer.entity.StateCode;
import com.logistics.app.customer.repository.CustomerRepository;
import com.logistics.app.customer.repository.CustomerRouteRateRepository;
import com.logistics.app.customer.repository.StateCodeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerRouteRateRepository routeRateRepository;
    private final StateCodeRepository stateCodeRepository;

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findByDeletedFalseOrderByName();
    }

    @Transactional(readOnly = true)
    public Customer getOrThrow(Long id) {
        return customerRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<StateCode> findAllStates() {
        return stateCodeRepository.findAllByOrderByStateNameAsc();
    }

    @Transactional(readOnly = true)
    public boolean isGstinTaken(String gstin, Long excludeId) {
        if (gstin == null || gstin.isBlank()) {
            return false;
        }
        return excludeId == null
                ? customerRepository.existsByGstinAndDeletedFalse(gstin)
                : customerRepository.existsByGstinAndDeletedFalseAndIdNot(gstin, excludeId);
    }

    public Customer create(CustomerForm form) {
        Customer customer = new Customer();
        applyForm(customer, form);
        return customerRepository.save(customer);
    }

    public Customer update(Long id, CustomerForm form) {
        Customer customer = getOrThrow(id);
        applyForm(customer, form);
        return customerRepository.save(customer);
    }

    public void softDelete(Long id) {
        Customer customer = getOrThrow(id);
        customer.setDeleted(true);
        customerRepository.save(customer);
    }

    private void applyForm(Customer customer, CustomerForm form) {
        customer.setName(form.getName());
        customer.setGstin(form.getGstin() == null || form.getGstin().isBlank() ? null : form.getGstin().toUpperCase());
        customer.setAddress(form.getAddress());
        customer.setState(form.getStateCode() == null || form.getStateCode().isBlank()
                ? null
                : stateCodeRepository.findById(form.getStateCode()).orElse(null));
        customer.setContactPerson(form.getContactPerson());
        customer.setContactPhone(form.getContactPhone());
        customer.setCreditPeriodDays(form.getCreditPeriodDays());
        customer.setRcmApplicable(form.isRcmApplicable());
    }

    @Transactional(readOnly = true)
    public List<CustomerRouteRate> getRouteRates(Long customerId) {
        return routeRateRepository.findByCustomerIdAndDeletedFalseOrderBySourceAscDestinationAsc(customerId);
    }

    public CustomerRouteRate upsertRouteRate(Long customerId, RouteRateForm form) {
        Customer customer = getOrThrow(customerId);
        CustomerRouteRate rate = routeRateRepository
                .findByCustomerIdAndSourceAndDestinationAndDeletedFalse(customerId, form.getSource(), form.getDestination())
                .orElseGet(CustomerRouteRate::new);

        rate.setCustomer(customer);
        rate.setSource(form.getSource());
        rate.setDestination(form.getDestination());
        rate.setRateAmount(form.getRateAmount());
        return routeRateRepository.save(rate);
    }
}
