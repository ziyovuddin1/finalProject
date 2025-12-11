package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.service.interfaces.PaymentService;

import java.util.UUID;

@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    @Override
    public String createPaymentSession(ShoppingCartDto shoppingCartDto) {
        String sessionId = UUID.randomUUID().toString();

        return "{ " +
                "\"sessionId\": \"" + sessionId + "\"," +
                "\"cartId\": \"" + shoppingCartDto.getCartId() + "\"," +
                "\"customerId\": \"" + shoppingCartDto.getCustomerId() + "\"," +
                "\"total\": " + shoppingCartDto.getTotal() + "," +
                "\"discount\": " + shoppingCartDto.getDiscount() +
                " }";
    }

    @Override
    public String handlePaymentEvent(String payload) {
        String status;
        if (payload.contains("success")) {
            status = "Payment succeeded, order status updated";
        } else if (payload.contains("failed")) {
            status = "Payment failed, order status updated";
        } else {
            status = "Payment event received";
        }

        return "{ \"payload\": \"" + payload + "\", \"status\": \"" + status + "\" }";
    }
}
