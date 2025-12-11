package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.service.interfaces.PaymentService;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/session")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isCustomerOwner(#shoppingCartDto.customerId)")
    public ResponseEntity<String> createCheckoutSession(
            @Valid @RequestBody ShoppingCartDto shoppingCartDto
    ) {
        String paymentUrl = paymentService.createPaymentSession(shoppingCartDto);
        return new ResponseEntity<>(paymentUrl, HttpStatus.CREATED);
    }

    @PostMapping("/event")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> handlePaymentWebhook(
            @RequestBody String payload
    ) {
        String response = paymentService.handlePaymentEvent(payload);
        return ResponseEntity.ok(response);
    }
}
