package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;

import java.util.List;


public interface ShoppingCartItemRepo extends JpaRepository<ShoppingCartItem, Long> {
    List<ShoppingCartItem> findAllByShoppingCartCartId(long cartId);
    void deleteAllByShoppingCartCartId(long cartId);
}