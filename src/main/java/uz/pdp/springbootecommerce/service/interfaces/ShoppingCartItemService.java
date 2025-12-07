package uz.pdp.springbootecommerce.service.interfaces;

import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;

import java.util.List;

public interface ShoppingCartItemService {

    ShoppingCartItemDto createShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto);
    List<ShoppingCartItemDto> createShoppingCartWithAllItems(List<ShoppingCartItemDto> shoppingCartItemDtos);
    ShoppingCartItemDto updateShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto);
    void deleteShoppingCartItem(Long cartItemId);
    void deleteAllShoppingCartItems(Long cartId);
    ShoppingCartItemDto getShoppingCartItem(Long cartItemId);
    List<ShoppingCartItemDto> getAllShoppingCartItems(Long cartId);
    ShoppingCartItem convertToShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto);
    ShoppingCartItemDto convertToShoppingCartItemDto(ShoppingCartItem shoppingCartItem);

    List<ShoppingCartItemDto> getAllShoppingCartItemsByCustomerId(Long customerId);
}