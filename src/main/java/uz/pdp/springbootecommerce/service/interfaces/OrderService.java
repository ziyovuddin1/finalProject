package uz.pdp.springbootecommerce.service.interfaces;

import org.springframework.data.domain.Page;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.entities.Address;
import uz.pdp.springbootecommerce.entities.Order;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.repo.MonthlyIncomeDto;

import java.util.List;
import java.util.Map;

public interface OrderService {

    OrderDto createOrder(OrderDto orderDto, User user) throws IllegalArgumentException;
    OrderDto updateOrder(OrderDto orderDto) throws IllegalArgumentException;
    void deleteOrder(Long orderId);
    OrderDto getOrder(Long orderId);
    List<OrderDto> getAllOrdersByCustomer(Long customerId);
    List<OrderDto> getAllOrders();
    List<OrderDto> getOrdersByCustomer(Long customerId);
    Page<OrderDto> getAllOrdersPerPage(int page, int size, String sortBy, String sortOrder);
    Page<OrderDto> getAllOrdersbyCustomerPerPage(long customerId, int page, int size, String sortBy, String sortOrder);
    Long getTotalOrdersCount();
    Long getTotalIncome();
    List<MonthlyIncomeDto> getTotalIncomeByMonth();
    Order convertToOrder(OrderDto orderDto);

    Order createOrderFromCart(Long userId, ShoppingCart cart, Address address);
    List<Order> getOrders(Long userId);

    User getUserByEmail(String email);
}