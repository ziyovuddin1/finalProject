package uz.pdp.springbootecommerce.utils;

import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;

@Component
@Profile({"prod","uat","dev"})
public class ApplicationInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final CustomerService customerService;
    private final String adminPassword;

    public ApplicationInitializer(
            CustomerService customerService,
            @Value("${admin.password}") String adminPassword
    ) {
        this.customerService = customerService;
        this.adminPassword = adminPassword;
    }

    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        insertAdminUser();
    }

    private void insertAdminUser() {
        String adminEmail = "admin@gmail.com";
        try {
            customerService.getCustomerByEmail(adminEmail);
        } catch (ResourceNotFoundException e) {
            NewCustomerDto adminUser = NewCustomerDto.builder()
                    .email(adminEmail)
                    .firstName("Admin")
                    .lastName("User")
                    .phoneNumber("1234567890")
                    .password(adminPassword)
                    .build();
            customerService.createCustomer(adminUser);
        }
    }

}