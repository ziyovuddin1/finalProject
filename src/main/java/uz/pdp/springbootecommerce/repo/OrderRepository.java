package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Order;

import java.util.UUID;

public interface OrderRepository extends Repository<Order, UUID> {
}