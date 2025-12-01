package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.mail.Session;
import jakarta.validation.Valid;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;

public interface PaymentService {
    String createPaymentSession(@Valid ShoppingCartDto shoppingCartDto);

    void handlePaymentEvent(String payload);
}