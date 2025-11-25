package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.service.interfaces.OrderService;

import java.util.List;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private static final String ORDER_ITEMS = "orderItems";

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<EntityModel<OrderDto>> createOrder(
            @RequestBody @Valid OrderDto orderDto,
            @AuthenticationPrincipal User user
            ) {
        OrderDto order = orderService.createOrder(orderDto, user);
        EntityModel<OrderDto> orderDtoEntityModel = EntityModel.of(
                order,
                linkTo(methodOn(this.getClass()).getOrder(order.getOrderId())).withSelfRel(),
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(order.getOrderId())).withRel(ORDER_ITEMS)
        );
        return ResponseEntity.ok(orderDtoEntityModel);
    }

    @PutMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<EntityModel<OrderDto>> updateOrder(
            @PathVariable long orderId,
            @RequestBody @Valid OrderDto orderDto
    ) {
        orderDto.setOrderId(orderId);
        OrderDto order = orderService.updateOrder(orderDto);
        EntityModel<OrderDto> orderDtoEntityModel = EntityModel.of(
                order,
                linkTo(methodOn(this.getClass()).getOrder(orderId)).withSelfRel(),
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(order.getOrderId())).withRel(ORDER_ITEMS)
        );
        return ResponseEntity.ok(orderDtoEntityModel);
    }

    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable long orderId
    ) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<EntityModel<OrderDto>> getOrder(
            @PathVariable long orderId
    ) {
        OrderDto order = orderService.getOrder(orderId);
        EntityModel<OrderDto> orderDtoEntityModel = EntityModel.of(
                order,
                linkTo(methodOn(this.getClass()).getOrder(orderId)).withSelfRel(),
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(order.getOrderId())).withRel(ORDER_ITEMS)
        );
        return ResponseEntity.ok(orderDtoEntityModel);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwnerByCustomerId(#customerId)")
    public ResponseEntity<CollectionModel<OrderDto>> getAllOrdersForCustomer(
            @PathVariable long customerId
    ) {
        List<OrderDto> allOrdersByCustomer = orderService.getAllOrdersByCustomer(customerId);
        CollectionModel<OrderDto> orderDtoCollectionModel = CollectionModel.of(
                allOrdersByCustomer,
                linkTo(methodOn(OrderController.class).getAllOrdersForCustomer(customerId)).withSelfRel()
        );
        return ResponseEntity.ok(orderDtoCollectionModel);
    }



    @GetMapping("/customer/{customerId}/page")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwnerByCustomerId(#customerId)")
    public ResponseEntity<Page<EntityModel<OrderDto>>> getAllOrdersByCustomerPerPage(
            @PathVariable long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        Page<OrderDto> orderDtoPage = orderService.getAllOrdersbyCustomerPerPage(customerId, page, size, sortBy, sortOrder);
        return getEntityModelPage(orderDtoPage);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<CollectionModel<OrderDto>> getAllOrders() {
        List<OrderDto> orderDtoList = orderService.getAllOrders();
        CollectionModel<OrderDto> orderDtoCollectionModel = CollectionModel.of(
                orderDtoList,
                linkTo(methodOn(OrderController.class).getAllOrders()).withSelfRel()
        );
        return ResponseEntity.ok(orderDtoCollectionModel);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Long> getTotalOrdersCount() {
        return ResponseEntity.ok(orderService.getTotalOrdersCount());
    }

    @GetMapping("/income")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Long> getTotalIncome() {
        return ResponseEntity.ok(orderService.getTotalIncome());
    }

    @GetMapping("/income-by-month")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<List<Map<String, Double>>> getTotalIncomeByMonth() {
        return ResponseEntity.ok(orderService.getTotalIncomeByMonth());
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Page<EntityModel<OrderDto>>> getAllOrdersPerPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        Page<OrderDto> orderDtoPage = orderService.getAllOrdersPerPage(page, size, sortBy, sortOrder);
        return getEntityModelPage(orderDtoPage);
    }

    private ResponseEntity<Page<EntityModel<OrderDto>>> getEntityModelPage(Page<OrderDto> orderDtoPage) {
        Page<EntityModel<OrderDto>> entityModelPage = orderDtoPage.map(orderDto -> EntityModel.of(
                orderDto,
                linkTo(methodOn(OrderController.class).getOrder(orderDto.getOrderId())).withSelfRel(),
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(orderDto.getOrderId())).withRel(ORDER_ITEMS)));
        return new ResponseEntity<>(entityModelPage, HttpStatus.OK);
    }

}