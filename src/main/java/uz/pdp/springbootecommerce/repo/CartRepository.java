package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Cart;

import java.util.UUID;

public interface CartRepository extends Repository<Cart, UUID> {
}