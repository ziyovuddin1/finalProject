package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;

import java.util.List;


public interface ShoppingCartItemRepo extends JpaRepository<ShoppingCartItem, Long> {
    List<ShoppingCartItem> findAllByShoppingCartCartId(long cartId);

    void deleteAllByShoppingCartCartId(Long cartId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ShoppingCartItem sci WHERE sci.shoppingCart.cartId = :cartId")
    void deleteAllByShoppingCart_CartId(Long cartId);

}