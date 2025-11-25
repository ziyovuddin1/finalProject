package uz.pdp.springbootecommerce.service.impl;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import jakarta.mail.MessagingException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.entities.Address;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.AddressRepo;
import uz.pdp.springbootecommerce.repo.OrderRepo;
import uz.pdp.springbootecommerce.service.interfaces.*;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.util.Map;

@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final StripeService stripeService;
    private final ShoppingCartService shoppingCartService;
    private final ShoppingCartItemService shoppingCartItemService;
    private final OrderRepo orderRepo;
    private final CustomerService customerService;
    private final AddressRepo addressRepo;
    private final EmailService emailService;
    private static final String ORDER_ID_STRING = "order_id";
    private static final String CUSTOMERID_STRING = "customerId";
    private static final String CUSTOMER_ID_STRING = "customer_id";
    private static final String ORDER_STRING = "Order";
    private static final String INVALID_WEBHOOK_MSG = "Invalid webhook event received";

    @Override
    public Session createCheckoutSession(ShoppingCartDto shoppingCartDto) {
        ShoppingCartDto savedShoppingCartDto;
        try {
            savedShoppingCartDto = shoppingCartService.getCart(shoppingCartDto.getCustomerId());
        } catch (ResourceNotFoundException e) {
            savedShoppingCartDto = shoppingCartService.createCartWithItems(shoppingCartDto);
        }
        ShoppingCart shoppingCart = shoppingCartService.convertToShoppingCart(savedShoppingCartDto);
        try {
            return stripeService.createCheckoutSession(shoppingCart);
        } catch (StripeException ex) {
            throw new APIException(ex.getMessage());
        }
    }

    @Override
    @Transactional
    public void handleStripeEvent(StripeObject stripeObject) {
        if (stripeObject instanceof Session session) this.handleCheckoutSessionEvent(session);
        else if (stripeObject instanceof PaymentIntent paymentIntent) this.handlePaymentIntentEvent(paymentIntent);
        else {
            throw new APIException(INVALID_WEBHOOK_MSG, HttpStatus.BAD_REQUEST);
        }
    }

    @Override
    public void handleCheckoutSessionEvent(Session session) {
        Map<String, String> metadata = session.getMetadata();
        if ( metadata.get(ORDER_ID_STRING) != null && Long.parseLong(metadata.get(ORDER_ID_STRING)) > 0
                && metadata.get(CUSTOMER_ID_STRING) != null && Long.parseLong(metadata.get(CUSTOMER_ID_STRING)) > 0
        ) {
            if(session.getStatus().equals("complete")) handleCompletedCheckoutSession(metadata, session.getCustomerDetails().getAddress());
            else if(session.getStatus().equals("expired")) handleExpiredCheckoutSession(metadata);
        }
        else throw new APIException(INVALID_WEBHOOK_MSG, HttpStatus.BAD_REQUEST);
    }

    private void handleExpiredCheckoutSession(Map<String, String> metadata) {
        long orderId = Long.parseLong(metadata.get(ORDER_ID_STRING));
        long customerId = Long.parseLong(metadata.get(CUSTOMER_ID_STRING));
        orderRepo.findById(orderId)
                .ifPresentOrElse(
                        order -> {
                            if (order.getCustomer().getCustomerId() == customerId) {
                                order.setOrderStatus(AppConstant.OrderStatus.ORDER_EXPIRED);
                                orderRepo.save(order);
                            } else {
                                throw new ResourceNotFoundException(ORDER_STRING, CUSTOMERID_STRING, customerId);
                            }
                        },
                        () -> {
                            throw new ResourceNotFoundException(ORDER_STRING, "id", customerId);
                        }
                );
    }

    private void handleCompletedCheckoutSession(Map<String, String> metadata, com.stripe.model.Address stripeAddress) {
        long orderId = Long.parseLong(metadata.get(ORDER_ID_STRING));
        long customerId = Long.parseLong(metadata.get(CUSTOMER_ID_STRING));
        orderRepo.findById(orderId)
                .ifPresentOrElse(
                        order -> {
                            if (order.getCustomer().getCustomerId() == customerId) {
                                CustomerDto customer = customerService.getCustomerById(customerId);
                                customerService.updateCustomer(customer, customerId);

                                shoppingCartItemService.deleteAllShoppingCartItems(customer.getShoppingCart().getCartId());

                                order.setTotal(Math.round(order.getTotal()));

                                Address address = Address.builder()
                                        .addressId(order.getAddress() != null ? order.getAddress().getAddressId() : null)
                                        .addLine1(stripeAddress.getLine1())
                                        .addLine2(stripeAddress.getLine2())
                                        .city(stripeAddress.getCity())
                                        .state(stripeAddress.getState())
                                        .country(stripeAddress.getCountry())
                                        .postalCode(Integer.parseInt(stripeAddress.getPostalCode()))
                                        .build();

                                Address savedAddress = addressRepo.save(address);
                                order.setAddress(savedAddress);
                                order.setOrderStatus(AppConstant.OrderStatus.ORDER_PLACED);
                                order = orderRepo.save(order);

                                Context context = new Context();
                                context.setVariable("order", order);

                                try {
                                    emailService.sendMimeMessage(
                                            customer.getEmail(),
                                            "Order Confirmation",
                                            context,
                                            "orderConfirmation"
                                    );
                                } catch (MessagingException e) {
                                    throw new APIException("Failed to send order confirmation email", e);
                                }

                            } else {
                                throw new ResourceNotFoundException(ORDER_STRING, CUSTOMERID_STRING, customerId);
                            }
                        },
                        () -> {
                            throw new ResourceNotFoundException(ORDER_STRING, "id", customerId);
                        }
                );
    }

    @Override
    public void handlePaymentIntentEvent(PaymentIntent paymentIntent) {
        Map<String, String> metadata = paymentIntent.getMetadata();

        if (
                paymentIntent.getStatus().equals("canceled")
                        && metadata.get(ORDER_ID_STRING) != null && Long.parseLong(metadata.get(ORDER_ID_STRING)) > 0
                        && metadata.get(CUSTOMER_ID_STRING) != null && Long.parseLong(metadata.get(CUSTOMER_ID_STRING)) > 0
        ) {
            long orderId = Long.parseLong(metadata.get(ORDER_ID_STRING));
            long customerId = Long.parseLong(metadata.get(CUSTOMER_ID_STRING));
            orderRepo.findById(orderId)
                    .ifPresentOrElse(
                            order -> {
                                if (order.getCustomer().getCustomerId() == customerId) {
                                    order.setOrderStatus(AppConstant.OrderStatus.ORDER_FAILED);
                                    orderRepo.save(order);
                                } else {
                                    throw new ResourceNotFoundException(ORDER_STRING, CUSTOMERID_STRING, customerId);
                                }
                            },
                            () -> {
                                throw new ResourceNotFoundException(ORDER_STRING, "id", customerId);
                            }
                    );
        }
        else throw new APIException(INVALID_WEBHOOK_MSG, HttpStatus.BAD_REQUEST);
    }
}