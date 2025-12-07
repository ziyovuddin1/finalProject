package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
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
        User loggedUser = userService.getUserByEmail(username);

        User customerUser;
        try {
            customerUser = customerService.getUserForCustomer(customerId);
        } catch (Exception e) {
            System.out.println("Customer not found or user is null: " + e.getMessage());
            return false;
        }

        if (customerUser == null) {
            System.out.println("customerUser = NULL");
            return false;
        }

        System.out.println("loggedUserId = " + loggedUser.getUserId());
        System.out.println("customerUserId = " + customerUser.getUserId());

        return customerUser.getUserId().equals(loggedUser.getUserId());
    }
}

