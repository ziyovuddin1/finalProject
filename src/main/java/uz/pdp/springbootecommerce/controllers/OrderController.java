package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.OrderDto;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.repo.UserRepo;
import uz.pdp.springbootecommerce.service.interfaces.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepo userRepo;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDto> createOrder(
            @RequestBody @Valid OrderDto orderDto,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails.getUsername();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        OrderDto order = orderService.createOrder(orderDto, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }



    /*@PutMapping("/{orderId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDto> updateOrder(
            @PathVariable Long orderId,
            @RequestBody @Valid OrderDto orderDto,
            @AuthenticationPrincipal UserDetails userDetails // UserDetails orqali olish
    ) {
        // 1. User entity olish
        String email = userDetails.getUsername();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. DTO ga orderId o‘rnatish
        orderDto.setOrderId(orderId);

        // 3. Service orqali update qilish
        OrderDto updatedOrder = orderService.updateOrder(orderDto, user);

        return ResponseEntity.ok(updatedOrder);
    }*/



    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<Void> deleteOrder(@PathVariable long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwner(#orderId)")
    public ResponseEntity<OrderDto> getOrder(@PathVariable long orderId) {
        OrderDto order = orderService.getOrder(orderId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwnerByCustomerId(#customerId)")
    public ResponseEntity<List<OrderDto>> getAllOrdersForCustomer(@PathVariable long customerId) {
        List<OrderDto> allOrdersByCustomer = orderService.getAllOrdersByCustomer(customerId);
        return ResponseEntity.ok(allOrdersByCustomer);
    }

    @GetMapping("/customer/{customerId}/page")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOrderOwnerByCustomerId(#customerId)")
    public ResponseEntity<Page<OrderDto>> getAllOrdersByCustomerPerPage(
            @PathVariable long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        Page<OrderDto> orderDtoPage = orderService.getAllOrdersbyCustomerPerPage(customerId, page, size, sortBy, sortOrder);
        return ResponseEntity.ok(orderDtoPage);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        List<OrderDto> orderDtoList = orderService.getAllOrders();
        return ResponseEntity.ok(orderDtoList);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getTotalOrdersCount() {
        return ResponseEntity.ok(orderService.getTotalOrdersCount());
    }

//    @GetMapping("/income")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<Long> getTotalIncome() {
//        return ResponseEntity.ok(orderService.getTotalIncome());
//    }
//
//    @GetMapping("/income-by-month")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<List<Map<String, Double>>> getTotalIncomeByMonth() {
//        return ResponseEntity.ok(orderService.getTotalIncomeByMonth());
//    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDto>> getAllOrdersPerPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        Page<OrderDto> orderDtoPage = orderService.getAllOrdersPerPage(page, size, sortBy, sortOrder);
        return ResponseEntity.ok(orderDtoPage);
    }
}
