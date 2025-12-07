package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.controllers.OrderController;
import uz.pdp.springbootecommerce.controllers.OrderItemController;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.dtos.OrderItemDto;
import uz.pdp.springbootecommerce.entities.*;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.*;
import uz.pdp.springbootecommerce.service.interfaces.OrderService;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private final ShoppingCartItemRepo shoppingCartItemRepo;
    private final AddressRepo addressRepo;
    private final ProductService productService;
    private final UserRepo userRepo;

    @Override
    @Transactional
    public OrderDto createOrder(OrderDto orderDto, User user) throws IllegalArgumentException {
        if(orderDto == null) throw new IllegalArgumentException("Order DTO cannot be null");
        if(user == null) throw new IllegalArgumentException("User cannot be null");

        // Customer olish
        Customer customer = customerRepo.findByUser_UserId(user.getUserId());
        if(customer == null) throw new RuntimeException("Customer not found for this user");

        // Address yaratish
        Address address = orderDto.getAddress().toEntity();
        address = addressRepo.save(address); // yangi address saqlanadi

        // Order yaratish
        Order order = new Order();
        order.setCustomer(customer);
        order.setAddress(address);
        order.setOrderStatus(AppConstant.OrderStatus.ORDER_CREATED);

        // Order items mapping
        List<OrderItem> items = orderDto.getOrderItems().stream().map(itemDto -> {
            Product product = productService.productDtoToEntity(itemDto.getProduct());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());

            return orderItem;
        }).toList();

        order.setOrderItems(items);

        // Order saqlash
        Order savedOrder = orderRepo.save(order);

        // Entity → DTO
        return orderToDto(savedOrder);
    }

    @Override
    @Transactional
    public OrderDto updateOrder(OrderDto orderDto, User user) {
        Order order = orderRepo.findById(orderDto.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderDto.getOrderId()));

        // 2. Order statusni update qilish
        if (orderDto.getOrderStatus() != null) {
            order.setOrderStatus(orderDto.getOrderStatus());
        }

        // 3. Address update qilish
        if (orderDto.getAddress() != null) {
            Address address = modelMapper.map(orderDto.getAddress(), Address.class);
            address = addressRepo.save(address); // saqlaymiz
            order.setAddress(address);
        }

        // 4. Customer update qilish
        Customer customer = customerRepo.findById(orderDto.getCustomer().getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", orderDto.getCustomer().getCustomerId()));
        order.setCustomer(customer);

        // 5. Faqat mavjud OrderItem larni update qilish
        List<OrderItem> existingItems = new ArrayList<>();
        for (OrderItemDto itemDto : orderDto.getOrderItems()) {
            if (itemDto.getOrderItemId() != null) {
                OrderItem item = orderItemsRepo.findById(itemDto.getOrderItemId())
                        .orElseThrow(() -> new ResourceNotFoundException("OrderItem", "id", itemDto.getOrderItemId()));
                item.setQuantity(itemDto.getQuantity());
                item.setProduct(productService.productDtoToEntity(itemDto.getProduct()));
                existingItems.add(item);
            }
        }

        // 6. Order ga set qilish va save qilish
        order.setOrderItems(existingItems);
        order = orderRepo.save(order);

        return modelMapper.map(order, OrderDto.class);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public void deleteOrder(Long orderId) {
        this.orderRepo.findById(orderId)
                .ifPresentOrElse(this.orderRepo::delete, () -> {
                    throw new ResourceNotFoundException("Order", "id", orderId);
                });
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
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        List<Order> orders = orderRepo.findAll();

        orders.forEach(order -> {
            order.getOrderItems().size(); // lazy initialize
            order.getAddress();           // lazy initialize
        });

        return orders.stream().map(this::orderToDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long orderId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        order.getOrderItems().size(); // lazy initialize
        order.getAddress();           // lazy initialize

        return orderToDto(order);
    }


    @Override
    public List<OrderDto> getOrdersByCustomer(Long customerId) {
        List<Order> orders = orderRepo.findAllWithItemsAndAddressByCustomerId(customerId);
        return orders.stream().map(this::orderToDto).toList();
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

    @Override
    @Transactional
    public Order createOrderFromCart(Long userId, ShoppingCart cart, Address address) {
        if (cart == null || cart.getShoppingCartItems() == null || cart.getShoppingCartItems().isEmpty())
            throw new IllegalArgumentException("Cart is empty!");

        Customer customer = customerRepo.findByUser_UserId(userId);
        if (customer == null) throw new ResourceNotFoundException("Customer", "userId", userId);

        if (address == null) throw new IllegalArgumentException("Delivery address is required!");

        // 🔹 Address ni avval saqlash
        addressRepo.save(address);

        Order order = new Order();
        order.setCustomer(customer);
        order.setAddress(address); // endi persisted Address
        order.setOrderStatus(AppConstant.OrderStatus.ORDER_CREATED);
        order.setCreatedAt(LocalDateTime.now());

        // OrderItem larni yaratish
        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;
        for (ShoppingCartItem cartItem : cart.getShoppingCartItems()) {
            Product product = cartItem.getProduct();
            if (product == null) continue;

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());
            item.setItemPrice(product.getPrice());
            item.setTotalPrice(product.getPrice() * cartItem.getQuantity());

            total += item.getTotalPrice();
            orderItems.add(item);
        }

        if (orderItems.isEmpty()) throw new IllegalStateException("No products found in cart!");

        order.setOrderItems(orderItems);
        order.setTotal(total);

        // 🔹 Order va OrderItems saqlash
        orderRepo.save(order);
        orderItemsRepo.saveAll(orderItems);

        // Cart tozalash
        shoppingCartItemRepo.deleteAllByShoppingCart_CartId(cart.getCartId());

        return order;
    }


    @Override
    public List<Order> getOrders(Long userId) {
        Customer customer = customerRepo.findByUser_UserId(userId);
        if (customer == null) return List.of();

        return orderRepo.findAllByCustomer_CustomerId(customer.getCustomerId());
    }

    private OrderDto orderToDto(Order order) {
        OrderDto orderDto = this.modelMapper.map(order, OrderDto.class);
        orderDto.setOrderId(order.getOrderId());
        return orderDto;
    }

    private Order dtoToOrder(OrderDto orderDto) {
        return this.modelMapper.map(orderDto, Order.class);
    }

}