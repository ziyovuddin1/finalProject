package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartItemService;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/shopping-cart/{cartId}/items")
@RequiredArgsConstructor
public class ShoppingCartItemController {

    private final ShoppingCartItemService shoppingCartItemService;

    @PostMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> createShoppingCartItem(
            @PathVariable Long cartId,
            @RequestBody @Valid ShoppingCartItemDto shoppingCartItemDto
    ) {
        shoppingCartItemDto.setCartId(cartId);
        ShoppingCartItemDto shoppingCartItem = shoppingCartItemService.createShoppingCartItem(shoppingCartItemDto);
        return ResponseEntity.status(201).body(shoppingCartItem);
    }

    @PutMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> updateShoppingCartItem(
            @PathVariable Long cartId,
            @RequestBody @Valid ShoppingCartItemDto shoppingCartItemDto
    ) {
        shoppingCartItemDto.setCartId(cartId);
        ShoppingCartItemDto shoppingCartItem = shoppingCartItemService.updateShoppingCartItem(shoppingCartItemDto);
        return ResponseEntity.ok(shoppingCartItem);
    }

    @DeleteMapping("/{cartItemId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<Void> deleteShoppingCartItem(
            @PathVariable Long cartId,
            @PathVariable Long cartItemId
    ) {
        shoppingCartItemService.deleteShoppingCartItem(cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<Void> deleteAllShoppingCartItems(@PathVariable Long cartId) {
        shoppingCartItemService.deleteAllShoppingCartItems(cartId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{cartItemId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> getShoppingCartItem(
            @PathVariable long cartId,
            @PathVariable long cartItemId
    ) {
        ShoppingCartItemDto item = shoppingCartItemService.getShoppingCartItem(cartItemId);
        return ResponseEntity.ok(item);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<List<ShoppingCartItemDto>> getAllShoppingCartItems(@PathVariable Long cartId) {
        List<ShoppingCartItemDto> allShoppingCartItems = shoppingCartItemService.getAllShoppingCartItems(cartId);
        return ResponseEntity.ok(allShoppingCartItems);
    }
}
