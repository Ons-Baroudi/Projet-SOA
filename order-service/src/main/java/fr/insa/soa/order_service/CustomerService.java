package fr.insa.soa.order_service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    public Optional<Customer> getCustomer(Long id) {
        return repository.findById(id);
    }

    public Customer createCustomer(Customer c) {
        return repository.save(c);
    }

    public Optional<Customer> updateCustomer(Long id, Customer c) {
        Optional<Customer> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Customer customer = existing.get();
        customer.setName(c.getName());
        customer.setEmail(c.getEmail());
        return Optional.of(repository.save(customer));
    }

    public boolean deleteCustomer(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    public boolean exists(Long id) {
        return repository.existsById(id);
    }
}