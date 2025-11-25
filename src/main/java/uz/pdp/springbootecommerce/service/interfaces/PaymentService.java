package uz.pdp.springbootecommerce.service.interfaces;

import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;

public interface PaymentService {

    Session createCheckoutSession(ShoppingCartDto shoppingCartDto);

    void handleCheckoutSessionEvent(Session session);

    void handlePaymentIntentEvent(PaymentIntent paymentIntent);

    void handleStripeEvent(StripeObject stripeObject);

}