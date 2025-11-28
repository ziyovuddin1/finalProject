package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.controllers.OrderController;
import uz.pdp.springbootecommerce.controllers.OrderItemController;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.entities.*;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CustomerRepo;
import uz.pdp.springbootecommerce.repo.OrderItemRepo;
import uz.pdp.springbootecommerce.repo.OrderRepo;
import uz.pdp.springbootecommerce.service.interfaces.OrderService;
import java.util.List;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static uz.pdp.springbootecommerce.utils.AppConstant.OrderItem.ORDER_ITEMS;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CUSTOMER;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.ORDER;

@Service
@AllArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepo orderRepo;
    private final CustomerRepo customerRepo;
    private final OrderItemRepo orderItemsRepo;
    private final ModelMapper modelMapper;

    @Override
    public OrderDto createOrder(OrderDto orderDto, User user) throws IllegalArgumentException {
        if (orderDto == null) throw new IllegalArgumentException("Order DTO cannot be null");
        Order order = dtoToOrder(orderDto);
        order.setCustomer(customerRepo.findByUser_UserId(user.getUserId()));
        Order savedOrder = this.orderRepo.save(order);
        return orderToDto(savedOrder);
    }

    @Override
    public OrderDto updateOrder(OrderDto orderDto) {
        Order savedOrder = this.orderRepo.findById(orderDto.getOrderId())
                        .orElseThrow(
                                () -> new ResourceNotFoundException(ORDER.getValue(), "id", orderDto.getOrderId())
                        );
        savedOrder.setOrderStatus(orderDto.getOrderStatus());
//        TODO: Remove null check after Address is implemented in Order
        if(orderDto.getAddress()!=null) savedOrder.setAddress(this.modelMapper.map(orderDto.getAddress(), Address.class));
        Customer customer = this.customerRepo.findById(orderDto.getCustomer().getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER.getValue(), "id", orderDto.getCustomer().getCustomerId()));
        savedOrder.setCustomer(customer);
        savedOrder.setOrderStatus(orderDto.getOrderStatus());
        Order finalSavedOrder = savedOrder;
        List<OrderItem> orderItems = orderDto.getOrderItems().stream()
                .map(orderItemDto -> {
                    OrderItem orderItem = this.modelMapper.map(orderItemDto, OrderItem.class);
                    orderItem.setOrder(finalSavedOrder);
                    return orderItem;
                })
                .toList();
        List<OrderItem> savedOrderItems = orderItemsRepo.saveAllAndFlush(orderItems);
        savedOrder.setOrderItems(savedOrderItems);
        savedOrder = this.orderRepo.save(savedOrder);

        return orderToDto(savedOrder);
    }

    @Override
    public void deleteOrder(Long orderId) {
        this.orderRepo.findById(orderId)
                .ifPresentOrElse(this.orderRepo::delete, () -> {
                    throw new ResourceNotFoundException("Order", "id", orderId);
                });
    }

    @Override
    public OrderDto getOrder(Long orderId) {
        return this.orderRepo.findById(orderId)
                .map(this::orderToDto)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }
    @Override
    public List<OrderDto> getAllOrdersByCustomer(Long customerId) {
        return this.orderRepo.findAllByCustomer_CustomerId(customerId)
                .stream()
                .map(this::orderToDto)
                .toList();
    }

    @Override
    public Page<OrderDto> getAllOrdersbyCustomerPerPage(long customerId, int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        Page<Order> ordersPage = orderRepo.findAllByCustomer_CustomerId(pageRequest, customerId);
        return ordersPage.map(this::orderToDto);
    }

    @Override
    public List<OrderDto> getAllOrders() {
        return this.orderRepo.findAll()
                .stream()
                .map(this::orderToDto)
                .toList();
    }

    @Override
    public Page<OrderDto> getAllOrdersPerPage(int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        Page<Order> ordersPage = orderRepo.findAll(pageRequest);
        return ordersPage.map(this::orderToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalOrdersCount() {
        return this.orderRepo.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalIncome() {
        Double totalIncome = this.orderRepo.getTotalIncome();
        return totalIncome.longValue();
    }


    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Double>> getTotalIncomeByMonth() {
        return this.orderRepo.getTotalIncomeByMonth();
    }

    @Override
    public Order convertToOrder(OrderDto orderDto) {
        return dtoToOrder(orderDto);
    }

    private OrderDto orderToDto(Order order) {
        OrderDto orderDto = this.modelMapper.map(order, OrderDto.class);
        orderDto.setOrderId(order.getOrderId());
        return orderDto;
    }

    private Order dtoToOrder(OrderDto orderDto) {
        return this.modelMapper.map(orderDto, Order.class);
    }

    public ResponseEntity<Page<EntityModel<OrderDto>>> getEntityModelPage(Page<OrderDto> orderDtoPage) {
        Page<EntityModel<OrderDto>> entityModelPage = orderDtoPage.map(orderDto -> EntityModel.of(
                orderDto,
                linkTo(methodOn(OrderController.class).getOrder(orderDto.getOrderId())).withSelfRel(),
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(orderDto.getOrderId())).withRel(String.valueOf(ORDER_ITEMS))));
        return new ResponseEntity<>(entityModelPage, HttpStatus.OK);
    }

}