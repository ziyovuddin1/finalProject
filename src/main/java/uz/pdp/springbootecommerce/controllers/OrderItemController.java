package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.OrderItemDto;
import uz.pdp.springbootecommerce.service.interfaces.OrderItemService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/order/{orderId}/items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<EntityModel<OrderItemDto>> createOrderItem(
            @PathVariable Long orderId,
            @RequestBody @Valid OrderItemDto orderItemDto
    ){
        orderItemDto.setOrderId(orderId);
        OrderItemDto orderItem = orderItemService.createOrderItem(orderItemDto);
        EntityModel<OrderItemDto> orderItemDtoEntityModel = EntityModel.of(
                orderItem
        );
        return new ResponseEntity<>(orderItemDtoEntityModel, HttpStatus.CREATED);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<EntityModel<OrderItemDto>> updateOrderItem(
            @PathVariable Long orderId,
            @RequestBody @Valid OrderItemDto orderItemDto
    ){
        orderItemDto.setOrderId(orderId);
        OrderItemDto orderItem = orderItemService.updateOrderItem(orderItemDto);
        EntityModel<OrderItemDto> orderItemDtoEntityModel = EntityModel.of(
                orderItem
        );
        return new ResponseEntity<>(orderItemDtoEntityModel, HttpStatus.OK);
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
    public ResponseEntity<EntityModel<OrderItemDto>> getOrderItem(
            @PathVariable long orderId,
            @PathVariable long orderItemId
    ){
        OrderItemDto orderItem = orderItemService.getOrderItem(orderItemId);
        EntityModel<OrderItemDto> orderItemDtoEntityModel = EntityModel.of(
                orderItem,
                linkTo(methodOn(OrderItemController.class).getOrderItem(orderId, orderItemId)).withSelfRel()
        );
        return ResponseEntity.ok(orderItemDtoEntityModel);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<CollectionModel<OrderItemDto>> getAllOrderItems(
            @PathVariable long orderId
    ){
        List<OrderItemDto> allOrderItems = orderItemService.getAllOrderItems(orderId);
        CollectionModel<OrderItemDto> orderItemDtoCollectionModel = CollectionModel.of(
                allOrderItems,
                linkTo(methodOn(OrderItemController.class).getAllOrderItems(orderId)).withSelfRel()
        );
        return ResponseEntity.ok(orderItemDtoCollectionModel);
    }

}