package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.util.Map;

@Component("paymentSecurity")
@RequiredArgsConstructor
public class PaymentSecurity {

    private final UserService userService;
    private final CustomerService customerService;

    public boolean isCustomerOwner(long customerId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);
        CustomerDto customer = customerService.getCustomerById(customerId);
        return customer.getCustomerId() == user.getUserId();
    }

    // Stripe event orqali tekshirish
    public boolean isCustomerOwnerByEvent(Map<String, String> payload) {
        Long customerId = Long.parseLong(payload.get("customer_id"));
        return isCustomerOwner(customerId);
    }
}

