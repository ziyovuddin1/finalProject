package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.User;

import java.util.List;

public interface CustomerService {

    CustomerDto createCustomer(NewCustomerDto newCustomerDto);
    CustomerDto updateCustomer(NewCustomerDto customerDto , Long customerId);
    List<CustomerDto> getAllCustomers();
    Page<CustomerDto> getAllCustomersByPage(int page, int size, String sortBy, String sortOrder);
    CustomerDto getCustomerById(Long customerId);
    CustomerDto getCustomerByEmail(String email);
    void deleteCustomer(Long customerId);
    User getUserForCustomer(Long customerId);
    Long getTotalCustomersCount();
    Customer convertToCustomer(NewCustomerDto customerDto);
    CustomerDto convertToCustomerDto(Customer customer);

    boolean existsByEmail(@NotBlank(message = "Email address is required") @Email(message = "Email address is not valid",
            regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    ) String email);

    void save(Customer customer);
}