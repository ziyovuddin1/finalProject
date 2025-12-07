package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

@Component("shoppingCartSecurity")
@RequiredArgsConstructor
public class ShoppingCartSecurity {

    private final UserService userService;
    private final ShoppingCartService shoppingCartService;

    public boolean isCartOwner(Long customerId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);

        ShoppingCartDto cart = shoppingCartService.getCart(customerId);

        return cart.getCustomerId().equals(user.getUserId());
    }

    /** cartId orqali tekshirish */
    public boolean isCartOwnerByCartId(Long cartId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByEmail(username);

        // Bu safar cartId bo‘yicha cartni topamiz
        ShoppingCartDto cart = shoppingCartService.getCart(cartId);

        return cart.getCustomerId().equals(user.getUserId());
    }
}

