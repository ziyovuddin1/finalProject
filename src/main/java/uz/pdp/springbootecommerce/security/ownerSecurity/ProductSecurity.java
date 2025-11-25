package uz.pdp.springbootecommerce.security.ownerSecurity;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.springbootecommerce.entities.Product;
import uz.pdp.springbootecommerce.repo.ProductRepo;

@Component("productSecurity")
@RequiredArgsConstructor
public class ProductSecurity {

    private ProductRepo productRepository;

    public boolean isProductOwner(Long productId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return false;
        }

        return product.getOwnerUsername().equals(username);
    }
}
