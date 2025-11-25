package uz.pdp.springbootecommerce.service.interfaces;

import uz.pdp.springbootecommerce.dtos.OrderItemDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.OrderItem;

import java.util.List;

public interface OrderItemService {

    OrderItemDto createOrderItem(OrderItemDto orderItemDto);
    List<OrderItemDto> createAllOrderItemsFromCartItems(List<ShoppingCartItemDto> shoppingCartItemDtos);
    List<OrderItemDto> createAllOrderItems(List<OrderItemDto> orderItemDtos);
    OrderItemDto updateOrderItem(OrderItemDto orderItemDto);
    void deleteOrderItem(long orderItemId);
    void deleteAllOrderItems(long orderId);
    OrderItemDto getOrderItem(long orderId);
    List<OrderItemDto> getAllOrderItems(long orderId);
    OrderItem convertToOrderItem(OrderItemDto orderItemDto);
    OrderItemDto convertToOrderItemDto(OrderItem orderItem);

}