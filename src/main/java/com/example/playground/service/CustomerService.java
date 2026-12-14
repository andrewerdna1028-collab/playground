package com.example.playground.service;

import com.example.playground.api.Requests.CustomerRequest;
import com.example.playground.domain.StoreModels.Customer;
import com.example.playground.repository.StoreRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final StoreRepository store;

    public CustomerService(StoreRepository store) { this.store = store; }

    public List<Customer> list() { return store.customers().values().stream().toList(); }

    public Customer get(long id) {
        Customer customer = store.customers().get(id);
        if (customer == null) throw ApiException.notFound("Customer", id);
        return customer;
    }

    public Customer create(CustomerRequest request) {
        if (store.customers().values().stream().anyMatch(c -> c.email().equals(request.email()))) {
            throw ApiException.conflict("DUPLICATE_EMAIL", "Email already exists");
        }
        Instant now = Instant.now();
        long id = store.nextCustomerId();
        Customer customer = new Customer(id, request.name().trim(), request.email(), request.phone(),
                request.active() == null || request.active(), now, now);
        store.customers().put(id, customer);
        return customer;
    }

    public Customer update(long id, CustomerRequest request) {
        Customer current = get(id);
        Customer updated = new Customer(id, request.name().trim(), request.email(), request.phone(),
                request.active() == null ? current.active() : request.active(), current.createdAt(), Instant.now());
        store.customers().put(id, updated);
        return updated;
    }

    public Customer deactivate(long id) {
        Customer customer = get(id);
        Customer updated = new Customer(id, customer.name(), customer.email(), customer.phone(), false,
                customer.createdAt(), Instant.now());
        store.customers().put(id, updated);
        return updated;
    }
}
