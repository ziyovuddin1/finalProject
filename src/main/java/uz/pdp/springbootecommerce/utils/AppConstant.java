package uz.pdp.springbootecommerce.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class AppConstant {

    @AllArgsConstructor
    @Getter
    public enum RELATIONS {

        CATEGORY("Category"),
        CATEGORIES("Categories"),
        PRODUCT("Product"),
        PRODUCTS("Products"),
        CUSTOMER("Customer"),
        CUSTOMERS("Customers"),
        SHOPPING_CART("ShoppingCart"),
        SHOPPING_CARTS("ShoppingCarts"),
        SHOPPING_CART_ITEM("ShoppingCartItem"),
        ORDER("Order"),
        ORDER_DETAIL("Order Detail"),
        USER("User");
        private final String value;

    }

    @AllArgsConstructor
    @Getter
    public enum OrderStatus {
        ORDER_CREATED("ORDER_CREATED"),
        ORDER_PLACED("ORDER_PLACED"),
        ORDER_EXPIRED("ORDER_EXPIRED"),
        ORDER_CANCELLED("ORDER_CANCELLED"),
        ORDER_FAILED("ORDER_FAILED");
        private final String name;

    }

    @AllArgsConstructor
    @Getter
    public enum Role {
        USER("ROLE_USER"),
        ADMIN("ROLE_ADMIN"),
        CUSTOMER("ROLE_CUSTOMER");

        private final String value;
    }

    @AllArgsConstructor
    @Getter
    public enum OrderItem {
        ORDER_ITEMS("orderItems");
        private final String value;
    }

}
