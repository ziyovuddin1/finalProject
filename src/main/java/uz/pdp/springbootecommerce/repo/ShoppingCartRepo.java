package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.springbootecommerce.entities.ShoppingCart;

import java.util.Optional;


public interface ShoppingCartRepo extends JpaRepository<ShoppingCart, Long> {

    Optional<ShoppingCart> findByCustomer_CustomerId(long customerId);

    void deleteByCustomer_CustomerId(long customerId);

}