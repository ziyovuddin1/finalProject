package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.OrderItem;

import java.util.UUID;

public interface OrderItemRepository extends Repository<OrderItem, UUID> {
}