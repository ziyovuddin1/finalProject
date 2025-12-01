package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.service.interfaces.*;

@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {


    @Override
    public String createPaymentSession(ShoppingCartDto shoppingCartDto) {
        return "";
    }

    @Override
    public void handlePaymentEvent(String payload) {

    }
}
