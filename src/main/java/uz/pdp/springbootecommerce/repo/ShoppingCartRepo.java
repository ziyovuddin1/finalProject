package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.entities.ShoppingCart;

import java.util.Optional;


public interface ShoppingCartRepo extends JpaRepository<ShoppingCart, Long> {

    Optional<ShoppingCart> findByCustomer_CustomerId(long customerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ShoppingCartItem sci WHERE sci.shoppingCart.cartId = :cartId")
    void deleteAllByShoppingCart_CartId(Long cartId);

    @Query("SELECT sc FROM ShoppingCart sc " +
            "LEFT JOIN FETCH sc.shoppingCartItems sci " +
            "LEFT JOIN FETCH sci.product " +
            "WHERE sc.customer.customerId = :customerId")
    Optional<ShoppingCart> findByCustomer_CustomerIdFetchItems(@Param("customerId") Long customerId);

    Optional<ShoppingCart> findByCustomerCustomerId(Long customerId);
}