package uz.pdp.springbootecommerce.service.interfaces;

import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.ShoppingCart;

import java.util.UUID;

public interface ShoppingCartService {

    ShoppingCart createCart(ShoppingCartDto shoppingCartDto);
    ShoppingCartDto createCartWithItems(ShoppingCartDto shoppingCartDto);
    ShoppingCartDto addOrUpdateItemInCart(ShoppingCartItemDto shoppingCartItemDto);
    ShoppingCartDto getCart(Long customerId);
    void deleteCart(Long customerId);
    ShoppingCart convertToShoppingCart(ShoppingCartDto shoppingCartDto);
    ShoppingCart getCartByUserId(Long userId);

    void createCart(ShoppingCart cart);
}