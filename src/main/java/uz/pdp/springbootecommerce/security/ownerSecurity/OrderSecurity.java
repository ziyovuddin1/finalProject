package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.entities.Order;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.OrderService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.util.Objects;

@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final UserService userService;
    private final OrderService orderService;

    public boolean isOrderOwner(Long orderId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);
        Order order = orderService.convertToOrder(orderService.getOrder(orderId));
        return order.getCustomer().getUser().getUserId() == user.getUserId();
    }

    public String isOrderOwnerByCustomerId(Long customerId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);
        if (Objects.equals(customerId, user.getUserId())) {
            return "true";
        } else {
            return "false";
        }
    }
}

