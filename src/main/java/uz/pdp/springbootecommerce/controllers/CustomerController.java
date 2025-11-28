package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.security.JwtService;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CUSTOMERS;

@Validated
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final JwtService jwtService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<EntityModel<CustomerDto>> createCustomer(
            @Valid @RequestBody NewCustomerDto newCustomerDto
    ) {
        if (customerService.existsByEmail(newCustomerDto.getEmail()) ||
                userService.existsByEmail(newCustomerDto.getEmail())) {
            throw new APIException("A customer with this email already exists");
        }

        CustomerDto createdCustomer = this.customerService.createCustomer(newCustomerDto);
        String jwt = this.jwtService.generateToken(this.userService.getUserByEmail(newCustomerDto.getEmail()));
        Link selfLink = linkTo(methodOn(CustomerController.class).getCustomer(createdCustomer.getCustomerId())).withSelfRel();
        Link customersLink = linkTo(methodOn(CustomerController.class).getAllCustomers()).withRel(CUSTOMERS.getValue());
        return ResponseEntity
                .created(URI.create(selfLink.getHref()))
                .header("Authorization", "Bearer " + jwt)
                .body(EntityModel.of(createdCustomer, selfLink, customersLink));
    }

    @PutMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @customerSecurity.isCustomerOwner(#customerId)")
    public ResponseEntity<EntityModel<CustomerDto>> updateCustomer(
            @Valid @RequestBody CustomerDto customerDto,
            @PathVariable Long customerId
    ) {
        CustomerDto updatedCustomer = this.customerService.updateCustomer(customerDto, customerId);
        Link selfLink = linkTo(CustomerController.class).slash(updatedCustomer.getCustomerId()).withSelfRel();
        return ResponseEntity.ok(EntityModel.of(updatedCustomer, selfLink));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse> deleteCustomer(
            @PathVariable Long customerId
    ) {
        try {
            this.customerService.deleteCustomer(customerId);
            return ResponseEntity.ok(new ApiResponse(
                    "Customer deleted successfully",
                    true
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EntityModel<CustomerDto>> getCustomer(
            @PathVariable Long customerId
    ) {
        CustomerDto customer = this.customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        } else {
            Link selfLink = linkTo(CustomerController.class).slash(customer.getCustomerId()).withSelfRel();
            Link allCategoriesLink = linkTo(CustomerController.class).slash("all").withRel(CUSTOMERS.getValue());
            return ResponseEntity.ok(EntityModel.of(customer, selfLink, allCategoriesLink));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CollectionModel<CustomerDto>> getAllCustomers(){
        List<CustomerDto> allCategories = this.customerService.getAllCustomers();
        return new ResponseEntity<>(
                CollectionModel.of(
                        allCategories,
                        linkTo(methodOn(CustomerController.class).getAllCustomers()).withSelfRel()
                ),
                HttpStatus.OK
        );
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
        return new ResponseEntity<>(allCustomersByPage,HttpStatus.OK);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getTotalCustomersCount() {
        return ResponseEntity.ok(this.customerService.getTotalCustomersCount());
    }

}