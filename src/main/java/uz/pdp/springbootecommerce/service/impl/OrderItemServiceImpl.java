package uz.pdp.springbootecommerce.service.impl;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import uz.pdp.springbootecommerce.dtos.OrderItemDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.Order;
import uz.pdp.springbootecommerce.entities.OrderItem;
import uz.pdp.springbootecommerce.entities.Product;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.OrderItemRepo;
import uz.pdp.springbootecommerce.repo.OrderRepo;
import uz.pdp.springbootecommerce.service.interfaces.OrderItemService;

import java.util.List;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.ORDER_DETAIL;

@Service
@AllArgsConstructor
@Transactional
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepo orderItemRepo;
    private final OrderRepo orderRepo;
    private final ModelMapper modelMapper;

    @Override
    public OrderItemDto createOrderItem(OrderItemDto orderItemDto) {
        OrderItem savedOrderItem = this.orderItemRepo.save(dtoToOrderItem(orderItemDto));
        this.orderRepo.findById(savedOrderItem.getOrder().getOrderId())
                .ifPresentOrElse(
                        savedOrderItem::setOrder,
                        () -> {
                            throw new ResourceNotFoundException(
                                    ORDER_DETAIL.getValue(),
                                    "orderId",
                                    savedOrderItem.getOrder().getOrderId()
                            );
                        });
        this.orderItemRepo.save(savedOrderItem);
        return orderItemToDto(savedOrderItem);
    }

    @Override
    public List<OrderItemDto> createAllOrderItemsFromCartItems(List<ShoppingCartItemDto> shoppingCartItemDtos) {
        List<OrderItemDto> orderItems = shoppingCartItemDtos.stream()
                .map(shoppingCartItemDto -> {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProduct(this.modelMapper.map(shoppingCartItemDto.getProduct(), Product.class));
                    orderItem.setQuantity(shoppingCartItemDto.getQuantity());
                    return orderItemToDto(orderItem);
                })
                .toList();
        return createAllOrderItems(orderItems);
    }

    @Override
    public List<OrderItemDto> createAllOrderItems(List<OrderItemDto> orderItemDtos) {
        List<OrderItem> orderItems = orderItemDtos.stream()
                .map(this::dtoToOrderItem)
                .toList();
        List<OrderItemDto> savedOrderItemsDto = this.orderItemRepo.saveAll(orderItems).stream()
                .map(this::orderItemToDto)
                .toList();
        if (savedOrderItemsDto.isEmpty()) {
            throw new RuntimeException("Failed to save order items");
        }
        return savedOrderItemsDto;
    }

    @Override
    public OrderItemDto updateOrderItem(OrderItemDto orderItemDto) {
        Order order = this.orderRepo.findById(orderItemDto.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderItemDto.getOrderId()));
        return this.orderItemRepo.findById(orderItemDto.getOrderItemId())
                .map(orderItem -> {
                    orderItem.setQuantity(orderItemDto.getQuantity());
                    orderItem.setProduct(this.modelMapper.map(orderItemDto.getProduct(), Product.class));
                    orderItem.setQuantity(orderItemDto.getQuantity());
                    orderItem.setOrder(order);
                    return orderItemToDto(this.orderItemRepo.save(orderItem));
                })
                .orElseThrow(() -> new RuntimeException("Order detail not found"));
    }

    @Override
    public void deleteOrderItem(long orderItemId) {
        this.orderItemRepo.findById(orderItemId)
                .ifPresentOrElse(orderItem -> {
                    this.orderItemRepo.deleteById(orderItemId);
                }, () -> {
                    throw new ResourceNotFoundException(ORDER_DETAIL.getValue(), "id", orderItemId);
                });
    }

    @Override
    public void deleteAllOrderItems(long orderId) {
        this.orderItemRepo.deleteAllByOrderOrderId(orderId);
    }

    @Override
    public OrderItemDto getOrderItem(long orderId) {
        return this.orderItemRepo.findById(orderId)
                .map(this::orderItemToDto)
                .orElseThrow(() -> new ResourceNotFoundException(ORDER_DETAIL.getValue(), "id", orderId));
    }

    @Override
    public List<OrderItemDto> getAllOrderItems(long orderId) {
        List<OrderItemDto> orderItemDtoList = this.orderItemRepo.findAllByOrderOrderId(orderId).stream()
                .map(this::orderItemToDto)
                .toList();
        if (orderItemDtoList.isEmpty()) {
            throw new ResourceNotFoundException(ORDER_DETAIL.getValue(), "orderId", orderId);
        }
        return orderItemDtoList;
    }

    @Override
    public OrderItem convertToOrderItem(OrderItemDto orderItemDto) {
        return dtoToOrderItem(orderItemDto);
    }

    @Override
    public OrderItemDto convertToOrderItemDto(OrderItem orderItem) {
        return orderItemToDto(orderItem);
    }

    private OrderItemDto orderItemToDto(OrderItem orderItem) {
        return this.modelMapper.map(orderItem, OrderItemDto.class);
    }

    private OrderItem dtoToOrderItem(OrderItemDto orderItemDto) {
        return this.modelMapper.map(orderItemDto, OrderItem.class);
    }

}