package com.example.ecommerce.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.customer.CustomerDtos.CreateCustomerRequest;
import com.example.ecommerce.customer.CustomerDtos.CustomerResponse;
import com.example.ecommerce.customer.CustomerDtos.UpdateCustomerRequest;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse create(CreateCustomerRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists: " + request.email());
        }
        Customer customer = new Customer(
                request.firstName(), request.lastName(), request.email(), request.phone(), request.address());
        return CustomerResponse.from(repository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return CustomerResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(CustomerResponse::from);
    }

    public CustomerResponse update(Long id, UpdateCustomerRequest request) {
        Customer customer = findOrThrow(id);
        if (!customer.getEmail().equals(request.email()) && repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists: " + request.email());
        }
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        return CustomerResponse.from(repository.save(customer));
    }

    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    public Customer findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Customer", id));
    }
}
