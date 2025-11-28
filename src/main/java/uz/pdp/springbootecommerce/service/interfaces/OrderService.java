package uz.pdp.springbootecommerce.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.entities.Order;
import uz.pdp.springbootecommerce.entities.User;

import java.util.List;
import java.util.Map;

public interface OrderService {

    OrderDto createOrder(OrderDto orderDto, User user) throws IllegalArgumentException;
    OrderDto updateOrder(OrderDto orderDto);
    void deleteOrder(Long orderId);
    OrderDto getOrder(Long orderId);
    List<OrderDto> getAllOrdersByCustomer(Long customerId);
    List<OrderDto> getAllOrders();
    Page<OrderDto> getAllOrdersPerPage(int page, int size, String sortBy, String sortOrder);
    Page<OrderDto> getAllOrdersbyCustomerPerPage(long customerId, int page, int size, String sortBy, String sortOrder);
    Long getTotalOrdersCount();
    Long getTotalIncome();
    List<Map<String, Double>> getTotalIncomeByMonth();
    Order convertToOrder(OrderDto orderDto);
    ResponseEntity<Page<EntityModel<OrderDto>>> getEntityModelPage(Page<OrderDto> orderDtoPage);
}