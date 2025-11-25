package uz.pdp.springbootecommerce.controllers;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.LiveStripeResponseGetter;
import com.stripe.net.Webhook;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.service.interfaces.PaymentService;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    @Value("${stripe.endpoint.secret}")
    private String endpointSecret;

    @PostMapping("/create-checkout-session")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isCustomerOwner(#shoppingCartDto.customerId)")
    public ResponseEntity<String> createCheckoutSession(
        @Valid @RequestBody ShoppingCartDto shoppingCartDto
    ) {
        Session session = paymentService.createCheckoutSession(shoppingCartDto);
        return new ResponseEntity<>(
                session.getUrl(),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/webhook/stripe")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isCustomerOwnerByEvent(#payload)")
    public void handleStripeEvents(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            StripeObject stripeObject = StripeObject.deserializeStripeObject(
                    event.getData().getObject().toJson(),
                    event.getData().getObject().getClass(),
                    new LiveStripeResponseGetter()
            );

            paymentService.handleStripeEvent(stripeObject);

        } catch (SignatureVerificationException e) {
            throw new APIException("Invalid Event- signature verification failed", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new APIException("Error processing event", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}