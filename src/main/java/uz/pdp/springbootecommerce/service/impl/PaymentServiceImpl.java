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
        // Simulyatsiya uchun random session ID yaratiladi
        String sessionId = UUID.randomUUID().toString();

        // Shu yerda siz total, discount, va boshqa ma’lumotlarni log qilishingiz mumkin
        System.out.println("Creating payment session for cart ID: " + shoppingCartDto.getCartId());
        System.out.println("Customer ID: " + shoppingCartDto.getCustomerId());
        System.out.println("Total amount: " + shoppingCartDto.getTotal());
        System.out.println("Discount: " + shoppingCartDto.getDiscount());

        // Oddiy return qilib session ID beramiz
        return sessionId;
    }

    @Override
    public void handlePaymentEvent(String payload) {
        // Bu yerda payloadga qarab payment statusini update qilishingiz mumkin
        // Masalan payload = "{cartId:1, status:'success'}"
        System.out.println("Handling payment event: " + payload);

        // Simple mock logic
        if (payload.contains("success")) {
            System.out.println("Payment succeeded, updating order status...");
            // TODO: update order status in database
        } else if (payload.contains("failed")) {
            System.out.println("Payment failed, updating order status...");
            // TODO: update order status in database
        }
    }
}
