package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.security.JwtService;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final JwtService jwtService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CustomerDto> createCustomer(
            @Valid @RequestBody NewCustomerDto newCustomerDto
    ) {
        if (customerService.existsByEmail(newCustomerDto.getEmail()) ||
                userService.existsByEmail(newCustomerDto.getEmail())) {
            throw new APIException("A customer with this email already exists");
        }

        CustomerDto createdCustomer = this.customerService.createCustomer(newCustomerDto);
        String jwt = this.jwtService.generateToken(this.userService.getUserByEmail(newCustomerDto.getEmail()));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Authorization", "Bearer " + jwt)
                .body(createdCustomer);
    }

    @PutMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @customerSecurity.isCustomerOwner(#customerId)")
    public ResponseEntity<CustomerDto> updateCustomer(
            @Valid @RequestBody NewCustomerDto customerDto,
            @PathVariable Long customerId
    ) {
        CustomerDto updatedCustomer = this.customerService.updateCustomer(customerDto, customerId);
        return ResponseEntity.ok(updatedCustomer);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse> deleteCustomer(
            @PathVariable Long customerId
    ) {
        try {
            this.customerService.deleteCustomer(customerId);
            return ResponseEntity.ok(new ApiResponse("Customer deleted successfully", true));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @customerSecurity.isCustomerOwner(#customerId)")
    public ResponseEntity<CustomerDto> getCustomer(
            @PathVariable Long customerId
    ) {
        CustomerDto customer = this.customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(customer);
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerDto> getCurrentCustomer(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        CustomerDto customer = this.customerService.getCustomerByEmail(userDetails.getUsername());
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerDto>> getAllCustomers(){
        List<CustomerDto> allCustomers = this.customerService.getAllCustomers();
        return ResponseEntity.ok(allCustomers);
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CustomerDto>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "customerId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ){
        Page<CustomerDto> allCustomersByPage = this.customerService.getAllCustomersByPage(page, size, sortBy, sortOrder);
        return ResponseEntity.ok(allCustomersByPage);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getTotalCustomersCount() {
        return ResponseEntity.ok(this.customerService.getTotalCustomersCount());
    }

}
