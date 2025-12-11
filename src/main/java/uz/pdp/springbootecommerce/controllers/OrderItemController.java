package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.OrderItemDto;
import uz.pdp.springbootecommerce.service.interfaces.OrderItemService;

import java.util.List;


@RestController
@RequestMapping("/api/v1/order/{orderId}/items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderItemDto> createOrderItem(
            @PathVariable Long orderId,
            @RequestBody @Valid OrderItemDto orderItemDto
    ){
        orderItemDto.setOrderId(orderId);
        OrderItemDto orderItem = orderItemService.createOrderItem(orderItemDto);
        return new ResponseEntity<>(orderItem, HttpStatus.CREATED);
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<OrderItemDto> updateOrderItem(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @RequestBody @Valid OrderItemDto orderItemDto
    ){
        orderItemDto.setOrderId(orderId);
        orderItemDto.setOrderItemId(itemId);
        OrderItemDto orderItem = orderItemService.updateOrderItem(orderItemDto);
        return ResponseEntity.ok(orderItem);
    }

    @DeleteMapping("/{orderItemId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Void> deleteOrderItem(
            @PathVariable Long orderId,
            @PathVariable Long orderItemId
    ) {
        orderItemService.deleteOrderItem(orderItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Void> deleteAllOrderItems(
            @PathVariable Long orderId
    ) {
        orderItemService.deleteAllOrderItems(orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderItemId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<OrderItemDto> getOrderItem(
            @PathVariable Long orderId,
            @PathVariable Long orderItemId
    ){
        OrderItemDto orderItem = orderItemService.getOrderItem(orderItemId);
        return ResponseEntity.ok(orderItem);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<List<OrderItemDto>> getAllOrderItems(
            @PathVariable Long orderId
    ){
        List<OrderItemDto> allOrderItems = orderItemService.getAllOrderItems(orderId);
        return ResponseEntity.ok(allOrderItems);
    }

}