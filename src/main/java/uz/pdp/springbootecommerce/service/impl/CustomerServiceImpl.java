package uz.pdp.springbootecommerce.service.impl;

import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CustomerRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartRepo;
import uz.pdp.springbootecommerce.repo.UserRepo;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.util.List;
import java.util.Optional;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CUSTOMER;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.USER;

@Service
@AllArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final UserRepo userRepo;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final ShoppingCartRepo shoppingCartRepo;
    private final EmailServiceImpl emailService;

    @Override
    public CustomerDto createCustomer(@Valid NewCustomerDto newCustomerDto) {
        User user = User.builder()
                .email(newCustomerDto.getEmail())
                .password(passwordEncoder.encode(newCustomerDto.getPassword()))
                .role(newCustomerDto.getRole())
                .build();
        User newUser;
        try {
            newUser = this.userRepo.save(user);
        } catch (Exception e) {
            throw new APIException("Failed to save user");
        }

        Customer customer = newCustomerDtoToCustomer(newCustomerDto);
        customer.setUser(newUser);

        Customer newCustomer;
        try {
            newCustomer = this.customerRepo.save(customer);
            ShoppingCart shoppingCart = new ShoppingCart();
            shoppingCart.setCustomer(newCustomer);
            shoppingCart = shoppingCartRepo.save(shoppingCart);
            newCustomer.setShoppingCart(shoppingCart);
            newCustomer = this.customerRepo.save(newCustomer);
        } catch (Exception e) {
            throw e;
        }

        try{
            sendWelcomeEmail(newUser.getEmail(), newCustomer.getFirstName());
        } catch (MessagingException e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
        }

        return customerToDto(newCustomer);
    }

    @Override
    public CustomerDto updateCustomer(NewCustomerDto customerDto, Long customerId) {

        Customer customer = dtoToCustomer(customerDto);

        Customer customerFromDB = this.customerRepo.findById(customerId).
                orElseThrow(() -> new ResourceNotFoundException(
                        CUSTOMER.getValue(), "id", customerId));

        Long userId = customerFromDB.getUser().getUserId();

        User userForCustomerInDB = this.userRepo.findById(userId).
                orElseThrow(() -> new ResourceNotFoundException(
                        USER.getValue(), "id", userId));

        userForCustomerInDB.setEmail(customerDto.getEmail());
        Optional.ofNullable(customerDto.getRole())
                .ifPresent(userForCustomerInDB::setRole);

        User updatedUser = this.userRepo.save(userForCustomerInDB);

        customerFromDB.setUser(updatedUser);
        customerFromDB.setEmail(customerDto.getEmail());
        customerFromDB.setFirstName(customer.getFirstName());
        customerFromDB.setLastName(customer.getLastName());
        customerFromDB.setPhoneNumber(customer.getPhoneNumber());

        Customer updatedCustomer = this.customerRepo.save(customerFromDB);

        return customerToDto(updatedCustomer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        this.customerRepo.deleteById(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        return this.customerRepo.findAll().stream()
                .map(this::customerToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerDto> getAllCustomersByPage(int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        return this.customerRepo.findAll(pageRequest)
                .map(this::customerToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long customerId) {
        return this.customerRepo.findById(customerId)
                .map(this::customerToDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        CUSTOMER.getValue(), "id", customerId)
                );
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerByEmail(String email) {
        return this.customerRepo.findByEmail(email)
                .map(this::customerToDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        CUSTOMER.getValue(), "email", email)
                );
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserForCustomer(Long customerId) {
        return this.customerRepo.findById(customerId)
                .map(Customer::getUser)
                .orElseThrow(() -> new ResourceNotFoundException(
                        CUSTOMER.getValue(), "id", customerId)
                );
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalCustomersCount() {
        return this.customerRepo.count();
    }

    private void sendWelcomeEmail(String email, String firstName) throws MessagingException {
        Context context = new Context();
        context.setVariable("name", firstName);
        emailService.sendMimeMessage(email,"Welcome to Shopping!", context, "welcome");
    }

    @Override
    public Customer convertToCustomer(NewCustomerDto customerDto) {
        return dtoToCustomer(customerDto);
    }

    @Override
    public CustomerDto convertToCustomerDto(Customer customer) {
        return customerToDto(customer);
    }

    @Override
    public boolean existsByEmail(String email) {
        return customerRepo.existsByEmail(email);
    }

    @Override
    public void save(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

// Optional: validation, agar FirstName, LastName va Email bo‘sh bo‘lsa xato chiqarish
        if (customer.getFirstName() == null || customer.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name cannot be blank");
        }
        if (customer.getLastName() == null || customer.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name cannot be blank");
        }
        if (customer.getEmail() == null || customer.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        customer.setCreatedAt(java.time.LocalDateTime.now());
        customer.setUpdatedAt(java.time.LocalDateTime.now());

// repository orqali saqlash
        customerRepo.save(customer);
    }

    private Customer dtoToCustomer(NewCustomerDto customerDto){
        User user = User.builder()
                .email(customerDto.getEmail())
                .password(customerDto.getPassword())
                .role(customerDto.getRole())
                .build();
        Customer customer = this.modelMapper.map(customerDto, Customer.class);
        customer.setUser(user);
        return customer;
    }

    private Customer newCustomerDtoToCustomer(NewCustomerDto newCustomerDto){
        User user = User.builder()
                .email(newCustomerDto.getEmail())
                .password(passwordEncoder.encode(newCustomerDto.getPassword()))
                .role(AppConstant.Role.USER)
                .build();
        Customer customer = this.modelMapper.map(newCustomerDto, Customer.class);
        customer.setUser(user);
        return customer;
    }

    private CustomerDto customerToDto(Customer customer) {
        CustomerDto customerDto = this.modelMapper.map(customer, CustomerDto.class);
        customerDto.setEmail(customer.getUser().getEmail());
        customerDto.setRole(customer.getUser().getRole());
        return customerDto;
    }

}
