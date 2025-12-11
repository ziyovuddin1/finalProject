package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.validation.Valid;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;

public interface PaymentService {
    String createPaymentSession(@Valid ShoppingCartDto shoppingCartDto);

    String handlePaymentEvent(String payload);
}