package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

@Component("productSecurity")
@RequiredArgsConstructor
public class ProductSecurity {

    private final ProductService productService;
    private final UserService userService;

    public boolean isProductOwner(Long productId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        uz.pdp.springbootecommerce.entities.User loggedUser = userService.getUserByEmail(email);

        ProductDto product = productService.getProductById(productId);

        return product.getCreatedBy().equals(loggedUser.getUserId());
    }
}
