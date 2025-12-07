package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartItemService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shopping-cart/{cartId}/items")
@RequiredArgsConstructor
public class ShoppingCartItemController {

    private final ShoppingCartItemService itemService;

    @PostMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> createItem(
            @PathVariable Long cartId,
            @Valid @RequestBody ShoppingCartItemDto dto
    ) {
        dto.setCartId(cartId);
        ShoppingCartItemDto item = itemService.createShoppingCartItem(dto);
        return ResponseEntity.status(201).body(item);
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> updateItem(
            @PathVariable Long cartId,
            @PathVariable Long itemId,
            @Valid @RequestBody ShoppingCartItemDto dto
    ) {
        dto.setCartId(cartId);
        dto.setCartItemId(itemId);

        ShoppingCartItemDto item = itemService.updateShoppingCartItem(dto);
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long cartId,
            @PathVariable Long itemId
    ) {
        itemService.deleteShoppingCartItem(itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<Void> deleteAllItems(@PathVariable Long cartId) {
        itemService.deleteAllShoppingCartItems(cartId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{itemId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartItemDto> getItem(
            @PathVariable Long cartId,
            @PathVariable Long itemId
    ) {
        ShoppingCartItemDto item = itemService.getShoppingCartItem(itemId);
        return ResponseEntity.ok(item);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<List<ShoppingCartItemDto>> getAllItems(
            @PathVariable Long cartId
    ) {
        List<ShoppingCartItemDto> items = itemService.getAllShoppingCartItems(cartId);
        return ResponseEntity.ok(items);
    }
}
