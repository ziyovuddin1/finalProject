package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.springbootecommerce.entities.OrderItem;

import java.util.List;


public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {

    void deleteAllByOrderOrderId(long orderId);
    List<OrderItem> findAllByOrderOrderId(long orderId);

}