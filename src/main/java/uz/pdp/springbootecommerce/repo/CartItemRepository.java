package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.CartItem;

import java.util.UUID;

public interface CartItemRepository extends Repository<CartItem, UUID> {
}