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

    @PostMapping("/create-checkout-session")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isCustomerOwner(#shoppingCartDto.customerId)")
    public ResponseEntity<String> createCheckoutSession(
            @Valid @RequestBody ShoppingCartDto shoppingCartDto
    ) {
        // To‘lovni yaratish uchun PaymentService metodini chaqiramiz
        String paymentUrl = paymentService.createPaymentSession(shoppingCartDto);

        return new ResponseEntity<>(paymentUrl, HttpStatus.CREATED);
    }

    @PostMapping("/webhook")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> handlePaymentWebhook(
            @RequestBody String payload
    ) {
        // Oddiy webhook logikasi, Stripe-specific kod o‘chirilgan
        paymentService.handlePaymentEvent(payload);
        return ResponseEntity.ok("Webhook processed successfully");
    }
}
