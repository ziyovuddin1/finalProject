package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

@Component("customerSecurity")
@RequiredArgsConstructor
public class CustomerSecurity {

    private final UserService userService;
    private final CustomerService customerService;

    public boolean isCustomerOwner(Long customerId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);
        CustomerDto customer = customerService.getCustomerById(customerId);
        return customer.getCustomerId() == user.getUserId();
    }
}

