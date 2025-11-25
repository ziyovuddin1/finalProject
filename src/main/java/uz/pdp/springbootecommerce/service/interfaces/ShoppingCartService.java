package uz.pdp.springbootecommerce.service.interfaces;

import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.ShoppingCart;

public interface ShoppingCartService {

    ShoppingCart createCart(ShoppingCartDto shoppingCartDto);
    ShoppingCartDto createCartWithItems(ShoppingCartDto shoppingCartDto);
    ShoppingCartDto addOrUpdateItemInCart(ShoppingCartItemDto shoppingCartItemDto);
    ShoppingCartDto getCart(long customerId);
    void deleteCart(long customerId);
    ShoppingCart convertToShoppingCart(ShoppingCartDto shoppingCartDto);
}